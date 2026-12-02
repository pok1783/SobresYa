package com.saboresya.dominio.fachada;

import com.saboresya.dominio.adicion.CatalogoAdiciones;
import com.saboresya.dominio.adicion.ItemPedido;
import com.saboresya.dominio.adicion.PlatoBase;
import com.saboresya.dominio.entrega.FabricaEntregas;
import com.saboresya.dominio.error.RecursoNoEncontradoException;
import com.saboresya.dominio.error.SolicitudInvalidaException;
import com.saboresya.dominio.observador.Evento;
import com.saboresya.dominio.observador.ObservadorPedido;
import com.saboresya.dominio.observador.Resumen;
import com.saboresya.dominio.observador.ResumenVentas;
import com.saboresya.dominio.pago.PasarelaPago;
import com.saboresya.dominio.pedido.ConsecutivoPedidos;
import com.saboresya.dominio.pedido.Cobro;
import com.saboresya.dominio.pedido.LineaPedido;
import com.saboresya.dominio.pedido.Pedido;
import com.saboresya.dominio.pedido.PedidoBuilder;
import com.saboresya.dominio.pedido.RepositorioPedidos;
import com.saboresya.dominio.pedido.SolicitudPedido;
import com.saboresya.dominio.restaurante.Plato;
import com.saboresya.dominio.restaurante.ProveedorCarta;
import com.saboresya.dominio.restaurante.Restaurante;
import com.saboresya.dominio.tarifa.SelectorTarifa;
import com.saboresya.dominio.validacion.Validador;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Patron Facade: la unica puerta del dominio. El controlador llama a un metodo y no conoce
 * disponibilidad, tarifa, validacion, pago ni avisos. Tambien es el sujeto del Observer.
 * Las operaciones que cambian pedidos son synchronized: el servicio web atiende peticiones en paralelo.
 */
public final class ServicioPedidos {

    private final Map<Integer, Restaurante> restaurantes = new LinkedHashMap<>();
    private final ProveedorCarta cartas;
    private final CatalogoAdiciones adiciones;
    private final FabricaEntregas entregas;
    private final SelectorTarifa tarifas;
    private final Validador validaciones;
    private final PasarelaPago pasarela;
    private final RepositorioPedidos repositorio;
    private final Clock reloj;
    private final ResumenVentas resumen;
    private final List<ObservadorPedido> observadores = new CopyOnWriteArrayList<>();

    public ServicioPedidos(List<Restaurante> restaurantes, ProveedorCarta cartas, CatalogoAdiciones adiciones,
                           FabricaEntregas entregas, SelectorTarifa tarifas, Validador validaciones,
                           PasarelaPago pasarela, RepositorioPedidos repositorio, Clock reloj, ResumenVentas resumen) {
        restaurantes.forEach(r -> this.restaurantes.put(r.id(), r));
        this.cartas = cartas;
        this.adiciones = adiciones;
        this.entregas = entregas;
        this.tarifas = tarifas;
        this.validaciones = validaciones;
        this.pasarela = pasarela;
        this.repositorio = repositorio;
        this.reloj = reloj;
        this.resumen = resumen;
        suscribir(resumen);
    }

    public void suscribir(ObservadorPedido observador) {
        observadores.add(observador);
    }

    // ---------- F1 ----------
    public List<Restaurante> restaurantes() {
        return List.copyOf(restaurantes.values());
    }

    public boolean estaAbierto(Restaurante restaurante) {
        return restaurante.estaAbierto(LocalTime.now(reloj));
    }

    public List<Plato> carta(int restauranteId) {
        return cartas.carta(buscarRestaurante(restauranteId).id());
    }

    // ---------- F2 ----------
    public synchronized Pedido crearPedido(DatosPedido d) {
        if (d == null || d.restauranteId() == null) {
            throw new SolicitudInvalidaException("restauranteId es obligatorio");
        }
        if (d.items() == null || d.items().isEmpty()) {
            throw new SolicitudInvalidaException("El pedido debe tener al menos un plato");
        }
        Restaurante restaurante = buscarRestaurante(d.restauranteId());
        List<Plato> carta = cartas.carta(restaurante.id());

        PedidoBuilder builder = new PedidoBuilder()
                .restaurante(restaurante)
                .entrega(entregas.crear(d.entrega()))
                .tipoCliente(d.tipoCliente() == null ? "OCASIONAL" : d.tipoCliente())
                .primerPedido(Boolean.TRUE.equals(d.primerPedido()))
                .edad(d.edad())
                .propina(d.propina() == null ? 0 : d.propina())
                .notas(d.notas())
                .direccion(d.direccion());
        for (DatosPedido.ItemSolicitado item : d.items()) {
            builder.agregarLinea(armarLinea(item, carta, restaurante));
        }

        SolicitudPedido solicitud = builder.build();
        validaciones.validar(solicitud);
        Cobro cobro = tarifas.calcularMejor(solicitud);

        Pedido pedido = new Pedido(ConsecutivoPedidos.INSTANCIA.siguiente(), solicitud, cobro, LocalDateTime.now(reloj));
        repositorio.guardar(pedido);
        notificar(Evento.CREADO, pedido);
        return pedido;
    }

    private LineaPedido armarLinea(DatosPedido.ItemSolicitado item, List<Plato> carta, Restaurante restaurante) {
        if (item == null || item.platoId() == null) {
            throw new SolicitudInvalidaException("Cada item necesita platoId");
        }
        int cantidad = item.cantidad() == null ? 1 : item.cantidad();
        if (cantidad < 1) {
            throw new SolicitudInvalidaException("La cantidad debe ser al menos 1");
        }
        Plato plato = carta.stream().filter(p -> p.id() == item.platoId()).findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El plato " + item.platoId() + " no esta en la carta de " + restaurante.nombre()));
        ItemPedido decorado = new PlatoBase(plato);
        if (item.adiciones() != null) {
            for (String clave : item.adiciones()) {
                decorado = adiciones.aplicar(clave, decorado);
            }
        }
        return new LineaPedido(plato, decorado, cantidad);
    }

    // ---------- F3 ----------
    public Pedido consultar(long id) {
        return repositorio.buscar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido " + id));
    }

    // ---------- F4 ----------
    public synchronized Pedido confirmar(long id) {
        Pedido pedido = consultar(id);
        pedido.confirmar();
        notificar(Evento.CONFIRMADO, pedido);
        return pedido;
    }

    public synchronized Pedido cancelar(long id) {
        Pedido pedido = consultar(id);
        pedido.cancelar();
        notificar(Evento.CANCELADO, pedido);
        return pedido;
    }

    public synchronized Pedido entregar(long id) {
        Pedido pedido = consultar(id);
        pedido.entregar();
        notificar(Evento.ENTREGADO, pedido);
        return pedido;
    }

    // ---------- F5 ----------
    public synchronized Pedido pagar(long id, String medioPago) {
        Pedido pedido = consultar(id);
        String antes = pedido.estado();
        pedido.pagar(pasarela, medioPago == null || medioPago.isBlank() ? "TARJETA" : medioPago);
        notificar(Evento.PAGADO, pedido);
        if (!antes.equals(pedido.estado())) {   // pagar un PENDIENTE lo confirma
            notificar(Evento.CONFIRMADO, pedido);
        }
        return pedido;
    }

    // ---------- F6 ----------
    public Resumen resumen() {
        return resumen.instantanea();
    }

    private Restaurante buscarRestaurante(int id) {
        Restaurante r = restaurantes.get(id);
        if (r == null) {
            throw new RecursoNoEncontradoException("No existe el restaurante " + id);
        }
        return r;
    }

    private void notificar(Evento evento, Pedido pedido) {
        observadores.forEach(o -> o.alOcurrir(evento, pedido));
    }
}

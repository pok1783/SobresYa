package com.saboresya;

import com.saboresya.config.Ensamblador;
import com.saboresya.dominio.error.ConflictoException;
import com.saboresya.dominio.error.PagoRechazadoException;
import com.saboresya.dominio.error.RecursoNoEncontradoException;
import com.saboresya.dominio.error.SolicitudInvalidaException;
import com.saboresya.dominio.fachada.DatosPedido;
import com.saboresya.dominio.fachada.DatosPedido.ItemSolicitado;
import com.saboresya.dominio.fachada.ServicioPedidos;
import com.saboresya.dominio.observador.Resumen;
import com.saboresya.dominio.pedido.Pedido;
import com.saboresya.dominio.restaurante.Plato;
import com.saboresya.dominio.restaurante.Restaurante;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Paso 2 del metodo: el dominio probado en CONSOLA, sin Spring. Reproduce los escenarios
 * (pedido exitoso, errores de validacion, transiciones de estado, pago, resumen) y verifica
 * cada resultado. Ejecutar: java -cp target/classes com.saboresya.App   (termina con codigo 1 si algo falla)
 */
public class App {

    private static int fallos = 0;

    public static void main(String[] args) {
        ZoneId zona = ZoneId.of("America/Bogota");
        // Hora fija (15:00) para que los escenarios sean repetibles a cualquier hora del dia
        Clock reloj = Clock.fixed(LocalDate.of(2026, 11, 28).atTime(LocalTime.of(15, 0)).atZone(zona).toInstant(), zona);
        Ensamblador.Parametros params = new Ensamblador.Parametros(15000, 10, 18, 50000, 150);
        Ensamblador.Contexto ctx = Ensamblador.crear(params, reloj, aviso -> System.out.println("      >> " + aviso));
        ServicioPedidos servicio = ctx.servicio();

        titulo("F1. Restaurantes y carta (con Proxy de cache)");
        for (Restaurante r : servicio.restaurantes()) {
            System.out.println("  " + r.id() + ". " + r.nombre() + " " + r.horario()
                    + (servicio.estaAbierto(r) ? "  [ABIERTO]" : "  [CERRADO]"));
        }
        long t0 = System.nanoTime();
        List<Plato> carta = servicio.carta(1);
        long primera = (System.nanoTime() - t0) / 1_000_000;
        t0 = System.nanoTime();
        servicio.carta(1);
        servicio.carta(1);
        long siguientes = (System.nanoTime() - t0) / 1_000_000;
        System.out.println("  Carta de Burger Central: " + carta.size() + " platos");
        System.out.println("  1a consulta: " + primera + " ms | 2 consultas siguientes: " + siguientes + " ms");
        verificar("el proxy solo consulto 1 vez al sistema externo", ctx.cartaExterna().consultasRealizadas() == 1);
        verificar("la cache respondio 2 veces", ctx.carta().aciertos() == 2);

        titulo("F2. Pedido exitoso: 2 hamburguesas con queso y papas, moto, primer pedido");
        Pedido p1 = servicio.crearPedido(datos(1, "MOTO", "Calle 53 # 10-20", true, null, 0,
                item(101, 2, "queso", "papas")));
        imprimir(p1);
        verificar("decorator: (18000+3000+6000)*2 = 54000 de subtotal", p1.cobro().subtotal() == 54000);
        verificar("strategy: gana PRIMER_PEDIDO (54000+5000-8100 = 50900)",
                p1.cobro().tarifa().equals("PRIMER_PEDIDO") && p1.cobro().total() == 50900);
        verificar("el pedido queda PENDIENTE", p1.estado().equals("PENDIENTE"));

        titulo("F2. Otras tarifas");
        Pedido pPremium = servicio.crearPedido(datos(2, "MOTO", "Carrera 7 # 120-5", false, null, 0, "PREMIUM",
                item(201, 1)));
        verificar("PREMIUM: envio gratis y 5% (28000 - 1400 = 26600)", pPremium.cobro().total() == 26600);
        Pedido pGratis = servicio.crearPedido(datos(3, "MOTO", "Zona T", false, null, 0,
                item(301, 1), item(302, 1)));
        verificar("ENVIO_GRATIS desde 50000 (51000)", pGratis.cobro().tarifa().equals("ENVIO_GRATIS")
                && pGratis.cobro().total() == 51000);
        Pedido pNormal = servicio.crearPedido(datos(1, "RECOGER", null, false, null, 2000, item(101, 1)));
        verificar("NORMAL + propina (18000 + 0 + 2000)", pNormal.cobro().tarifa().equals("NORMAL")
                && pNormal.cobro().total() == 20000);

        titulo("F2. Errores de validacion (cadena de responsabilidad) y de datos");
        esperar("monto minimo", SolicitudInvalidaException.class,
                () -> servicio.crearPedido(datos(1, "RECOGER", null, false, null, 0, item(103, 1))));
        esperar("plato no disponible", ConflictoException.class,
                () -> servicio.crearPedido(datos(1, "RECOGER", null, false, null, 0, item(102, 1))));
        esperar("restaurante cerrado", ConflictoException.class,
                () -> servicio.crearPedido(datos(4, "RECOGER", null, false, null, 0, item(401, 2))));
        esperar("licor sin edad", SolicitudInvalidaException.class,
                () -> servicio.crearPedido(datos(1, "RECOGER", null, false, null, 0, item(101, 1), item(104, 1))));
        esperar("licor a menor de edad", SolicitudInvalidaException.class,
                () -> servicio.crearPedido(datos(1, "RECOGER", null, false, 16, 0, item(101, 1), item(104, 1))));
        esperar("moto sin direccion", SolicitudInvalidaException.class,
                () -> servicio.crearPedido(datos(1, "MOTO", null, false, null, 0, item(101, 1))));
        esperar("bicicleta con 5 platos", SolicitudInvalidaException.class,
                () -> servicio.crearPedido(datos(1, "BICICLETA", "Calle 1", false, null, 0, item(101, 5))));
        esperar("mas de 10 platos", SolicitudInvalidaException.class,
                () -> servicio.crearPedido(datos(1, "RECOGER", null, false, null, 0, item(101, 11))));
        esperar("tipo de entrega desconocido", SolicitudInvalidaException.class,
                () -> servicio.crearPedido(datos(1, "DRON", "Calle 1", false, null, 0, item(101, 1))));
        esperar("adicion desconocida", SolicitudInvalidaException.class,
                () -> servicio.crearPedido(datos(1, "RECOGER", null, false, null, 0, item(101, 1, "caviar"))));
        esperar("plato que no esta en la carta", RecursoNoEncontradoException.class,
                () -> servicio.crearPedido(datos(1, "RECOGER", null, false, null, 0, item(999, 1))));
        esperar("restaurante inexistente", RecursoNoEncontradoException.class,
                () -> servicio.crearPedido(datos(99, "RECOGER", null, false, null, 0, item(101, 1))));
        Pedido pAdulto = servicio.crearPedido(datos(1, "RECOGER", null, false, 25, 0, item(101, 1), item(104, 1)));
        verificar("licor con edad 25 se acepta", pAdulto.cobro().subtotal() == 30000);

        titulo("F3/F4. Estados: PENDIENTE -> CONFIRMADO -> CANCELADO");
        verificar("consultar devuelve el mismo pedido", servicio.consultar(p1.id()).id() == p1.id());
        esperar("consultar pedido inexistente", RecursoNoEncontradoException.class, () -> servicio.consultar(424242));
        servicio.confirmar(p1.id());
        verificar("p1 CONFIRMADO", p1.estado().equals("CONFIRMADO"));
        esperar("confirmar dos veces", ConflictoException.class, () -> servicio.confirmar(p1.id()));
        servicio.cancelar(p1.id());
        verificar("p1 CANCELADO", p1.estado().equals("CANCELADO"));
        esperar("confirmar un cancelado", ConflictoException.class, () -> servicio.confirmar(p1.id()));
        esperar("pagar un cancelado", ConflictoException.class, () -> servicio.pagar(p1.id(), "TARJETA"));
        esperar("cancelar un cancelado", ConflictoException.class, () -> servicio.cancelar(p1.id()));

        titulo("F5. Pago con pasarela externa (Adapter)");
        Pedido pagado = servicio.pagar(pPremium.id(), "TARJETA");
        verificar("pagar un PENDIENTE lo confirma y guarda la referencia",
                pagado.pagado() && pagado.estado().equals("CONFIRMADO") && pagado.referenciaPago().startsWith("TX-SY-"));
        esperar("pagar dos veces", ConflictoException.class, () -> servicio.pagar(pPremium.id(), "TARJETA"));
        esperar("pago rechazado por el banco", PagoRechazadoException.class,
                () -> servicio.pagar(pGratis.id(), "TARJETA_SIN_FONDOS"));
        verificar("tras el rechazo el pedido sigue PENDIENTE y sin pagar",
                pGratis.estado().equals("PENDIENTE") && !pGratis.pagado());
        servicio.pagar(pGratis.id(), "TARJETA");
        servicio.entregar(pGratis.id());
        verificar("pGratis ENTREGADO", pGratis.estado().equals("ENTREGADO"));
        esperar("cancelar un entregado", ConflictoException.class, () -> servicio.cancelar(pGratis.id()));
        esperar("entregar un pendiente", ConflictoException.class, () -> servicio.entregar(pNormal.id()));

        titulo("F6. Resumen (alimentado por el Observer)");
        Resumen r = servicio.resumen();
        System.out.println("  " + r);
        verificar("creados = 5", r.pedidosCreados() == 5);
        verificar("pagados = 2 (pPremium y pGratis)", r.pedidosPagados() == 2);
        verificar("platos vendidos = 3", r.platosVendidos() == 3);
        verificar("ingresos = 26600 + 51000 = 77600", r.ingresos() == 77600);
        verificar("cancelados = 1, entregados = 1", r.pedidosCancelados() == 1 && r.pedidosEntregados() == 1);

        titulo("Reembolso: cancelar un pedido ya pagado descuenta del resumen");
        servicio.cancelar(pPremium.id());
        verificar("ingresos baja a 51000", servicio.resumen().ingresos() == 51000);

        System.out.println();
        System.out.println(fallos == 0 ? "TODAS LAS VERIFICACIONES PASARON" : fallos + " VERIFICACIONES FALLARON");
        System.exit(fallos == 0 ? 0 : 1);
    }

    // ---------- ayudas de la consola ----------
    private static ItemSolicitado item(int platoId, int cantidad, String... adiciones) {
        return new ItemSolicitado(platoId, cantidad, List.of(adiciones));
    }

    private static DatosPedido datos(int restaurante, String entrega, String direccion, boolean primer, Integer edad,
                                     int propina, ItemSolicitado... items) {
        return datos(restaurante, entrega, direccion, primer, edad, propina, "OCASIONAL", items);
    }

    private static DatosPedido datos(int restaurante, String entrega, String direccion, boolean primer, Integer edad,
                                     int propina, String tipoCliente, ItemSolicitado... items) {
        return new DatosPedido(restaurante, List.of(items), entrega, tipoCliente, primer, edad, propina, "", direccion);
    }

    private static void imprimir(Pedido p) {
        System.out.println("  Pedido #" + p.id() + " [" + p.estado() + "] en " + p.solicitud().restaurante().nombre());
        p.solicitud().lineas().forEach(l -> System.out.println("    " + l.cantidad() + " x " + l.item().descripcion()
                + " = $" + l.total()));
        var c = p.cobro();
        System.out.println("    subtotal " + c.subtotal() + " + envio " + c.envio() + " - descuento " + c.descuento()
                + " + propina " + c.propina() + " = TOTAL " + c.total() + "  (tarifa " + c.tarifa() + ")");
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }

    private static void verificar(String descripcion, boolean condicion) {
        System.out.println("  [" + (condicion ? "OK " : "FALLO") + "] " + descripcion);
        if (!condicion) {
            fallos++;
        }
    }

    private static void esperar(String escenario, Class<? extends RuntimeException> tipo, Runnable accion) {
        try {
            accion.run();
            verificar(escenario + " -> debia fallar con " + tipo.getSimpleName(), false);
        } catch (RuntimeException e) {
            boolean correcto = tipo.isInstance(e);
            verificar(escenario + " -> " + e.getClass().getSimpleName() + ": " + e.getMessage(), correcto);
        }
    }
}

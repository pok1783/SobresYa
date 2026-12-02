package com.saboresya.config;

import com.saboresya.dominio.adicion.AdicionBebida;
import com.saboresya.dominio.adicion.AdicionPapas;
import com.saboresya.dominio.adicion.AdicionQuesoExtra;
import com.saboresya.dominio.adicion.AdicionSalsa;
import com.saboresya.dominio.adicion.CatalogoAdiciones;
import com.saboresya.dominio.entrega.EntregaBicicleta;
import com.saboresya.dominio.entrega.EntregaMoto;
import com.saboresya.dominio.entrega.EntregaRecoger;
import com.saboresya.dominio.entrega.FabricaEntregas;
import com.saboresya.dominio.fachada.ServicioPedidos;
import com.saboresya.dominio.observador.AvisoRepartidor;
import com.saboresya.dominio.observador.AvisoRestaurante;
import com.saboresya.dominio.observador.CorreoSimulado;
import com.saboresya.dominio.observador.ResumenVentas;
import com.saboresya.dominio.pago.AdaptadorPasarela;
import com.saboresya.dominio.pago.PasarelaBancoExterna;
import com.saboresya.dominio.pedido.RepositorioPedidosMemoria;
import com.saboresya.dominio.restaurante.CartaConCache;
import com.saboresya.dominio.restaurante.CartaExternaSimulada;
import com.saboresya.dominio.restaurante.Plato;
import com.saboresya.dominio.restaurante.Restaurante;
import com.saboresya.dominio.tarifa.SelectorTarifa;
import com.saboresya.dominio.tarifa.TarifaEnvioGratis;
import com.saboresya.dominio.tarifa.TarifaNormal;
import com.saboresya.dominio.tarifa.TarifaPrimerPedido;
import com.saboresya.dominio.tarifa.TarifaPremium;
import com.saboresya.dominio.validacion.Validador;
import com.saboresya.dominio.validacion.ValidadorDisponibilidad;
import com.saboresya.dominio.validacion.ValidadorEdad;
import com.saboresya.dominio.validacion.ValidadorEntrega;
import com.saboresya.dominio.validacion.ValidadorMaxPlatos;
import com.saboresya.dominio.validacion.ValidadorMontoMinimo;
import com.saboresya.dominio.validacion.ValidadorRestauranteAbierto;
import java.time.Clock;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Ensambla el dominio y carga los datos de ejemplo. Es Java puro (sin Spring) para que lo usen
 * tanto la consola (App) como Spring (SaboresyaConfig). Aqui vive TODA la variacion del sistema:
 * para agregar una tarifa, adicion, tipo de entrega o validacion se toca solo este archivo.
 */
public final class Ensamblador {

    private Ensamblador() {
    }

    public record Parametros(int montoMinimo, int maxPlatos, int edadMinima, int envioGratisDesde, long latenciaCartaMs) {
        public static Parametros porDefecto() {
            return new Parametros(15000, 10, 18, 50000, 150);
        }
    }

    public record Contexto(ServicioPedidos servicio, CartaExternaSimulada cartaExterna, CartaConCache carta) {
    }

    public static Contexto crear(Parametros p, Clock reloj, Consumer<String> avisos) {
        // --- datos de ejemplo ---
        List<Restaurante> restaurantes = List.of(
                new Restaurante(1, "Burger Central", "Chapinero", LocalTime.of(8, 0), LocalTime.of(23, 0)),
                new Restaurante(2, "Pizzeria Napoli", "Usaquen", LocalTime.of(11, 0), LocalTime.of(23, 0)),
                new Restaurante(3, "Sushi Tokio", "Zona T", LocalTime.of(12, 0), LocalTime.of(22, 0)),
                new Restaurante(4, "Cafe Madrugada", "Centro", LocalTime.of(5, 0), LocalTime.of(8, 0)));

        Map<Integer, List<Plato>> cartas = Map.of(
                1, List.of(new Plato(101, "Hamburguesa clasica", 18000, false, true),
                        new Plato(102, "Hamburguesa BBQ", 22000, false, false),
                        new Plato(103, "Perro caliente", 14000, false, true),
                        new Plato(104, "Cerveza artesanal", 12000, true, true)),
                2, List.of(new Plato(201, "Pizza margarita", 28000, false, true),
                        new Plato(202, "Pizza pepperoni", 32000, false, true),
                        new Plato(203, "Lasana", 26000, false, true),
                        new Plato(204, "Copa de vino tinto", 20000, true, true)),
                3, List.of(new Plato(301, "Roll California", 24000, false, true),
                        new Plato(302, "Roll tempura", 27000, false, true),
                        new Plato(303, "Sopa miso", 9000, false, true)),
                4, List.of(new Plato(401, "Calentado", 12000, false, true),
                        new Plato(402, "Arepa con huevo", 7000, false, true),
                        new Plato(403, "Cafe con leche", 4000, false, true)));

        // --- Proxy: la carta externa es lenta, se consulta a traves de la cache ---
        CartaExternaSimulada cartaExterna = new CartaExternaSimulada(cartas, p.latenciaCartaMs());
        CartaConCache carta = new CartaConCache(cartaExterna);

        // --- Decorator: adiciones disponibles ---
        CatalogoAdiciones adiciones = new CatalogoAdiciones()
                .registrar("queso", AdicionQuesoExtra::new)
                .registrar("papas", AdicionPapas::new)
                .registrar("salsa", AdicionSalsa::new)
                .registrar("bebida", AdicionBebida::new);

        // --- Factory Method: tipos de entrega ---
        FabricaEntregas entregas = new FabricaEntregas()
                .registrar("MOTO", EntregaMoto::new)
                .registrar("BICICLETA", EntregaBicicleta::new)
                .registrar("RECOGER", EntregaRecoger::new);

        // --- Strategy: tarifas ---
        SelectorTarifa tarifas = new SelectorTarifa(List.of(
                new TarifaNormal(),
                new TarifaEnvioGratis(p.envioGratisDesde()),
                new TarifaPrimerPedido(),
                new TarifaPremium()));

        // --- Chain of Responsibility: validaciones en orden ---
        Validador validaciones = Validador.cadena(
                new ValidadorRestauranteAbierto(reloj),
                new ValidadorDisponibilidad(),
                new ValidadorMaxPlatos(p.maxPlatos()),
                new ValidadorMontoMinimo(p.montoMinimo()),
                new ValidadorEdad(p.edadMinima()),
                new ValidadorEntrega());

        // --- Adapter: pasarela de pago externa ---
        AdaptadorPasarela pasarela = new AdaptadorPasarela(new PasarelaBancoExterna());

        // --- Facade + Observer ---
        ServicioPedidos servicio = new ServicioPedidos(restaurantes, carta, adiciones, entregas, tarifas, validaciones,
                pasarela, new RepositorioPedidosMemoria(), reloj, new ResumenVentas());
        servicio.suscribir(new AvisoRestaurante(avisos));
        servicio.suscribir(new AvisoRepartidor(avisos));
        servicio.suscribir(new CorreoSimulado(avisos));

        return new Contexto(servicio, cartaExterna, carta);
    }
}

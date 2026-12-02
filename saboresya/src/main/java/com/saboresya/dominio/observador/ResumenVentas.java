package com.saboresya.dominio.observador;

import com.saboresya.dominio.pedido.Pedido;
import java.util.Map;
import java.util.TreeMap;

/** Observador que arma el resumen (F6). Si se cancela un pedido ya pagado, se descuenta (reembolso). */
public final class ResumenVentas implements ObservadorPedido {

    private int creados, confirmados, cancelados, entregados, pagados, platosVendidos, ingresos;
    private final Map<String, Integer> porRestaurante = new TreeMap<>();

    @Override
    public synchronized void alOcurrir(Evento evento, Pedido pedido) {
        switch (evento) {
            case CREADO -> {
                creados++;
                porRestaurante.merge(pedido.solicitud().restaurante().nombre(), 1, Integer::sum);
            }
            case CONFIRMADO -> confirmados++;
            case ENTREGADO -> entregados++;
            case PAGADO -> {
                pagados++;
                platosVendidos += pedido.cantidadPlatos();
                ingresos += pedido.cobro().total();
            }
            case CANCELADO -> {
                cancelados++;
                if (pedido.pagado()) {
                    pagados--;
                    platosVendidos -= pedido.cantidadPlatos();
                    ingresos -= pedido.cobro().total();
                }
            }
        }
    }

    public synchronized Resumen instantanea() {
        return new Resumen(creados, confirmados, cancelados, entregados, pagados, platosVendidos, ingresos,
                new TreeMap<>(porRestaurante));
    }
}

package com.saboresya.dominio.observador;

import com.saboresya.dominio.pedido.Pedido;
import java.util.function.Consumer;

/** Solo se entera cuando un pedido confirmado necesita llevarse al cliente. */
public final class AvisoRepartidor implements ObservadorPedido {

    private final Consumer<String> salida;

    public AvisoRepartidor(Consumer<String> salida) {
        this.salida = salida;
    }

    @Override
    public void alOcurrir(Evento evento, Pedido p) {
        var entrega = p.solicitud().entrega();
        if (evento == Evento.CONFIRMADO && !"RECOGER".equals(entrega.tipo())) {
            salida.accept("[Repartidor " + entrega.tipo() + "] Pedido #" + p.id() + ": recoger en "
                    + p.solicitud().restaurante().nombre() + " y llevar a " + p.solicitud().direccion()
                    + " (~" + entrega.minutosEstimados() + " min)");
        }
    }
}

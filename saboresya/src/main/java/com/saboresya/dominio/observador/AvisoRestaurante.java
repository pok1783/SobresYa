package com.saboresya.dominio.observador;

import com.saboresya.dominio.pedido.Pedido;
import java.util.function.Consumer;

public final class AvisoRestaurante implements ObservadorPedido {

    private final Consumer<String> salida;

    public AvisoRestaurante(Consumer<String> salida) {
        this.salida = salida;
    }

    @Override
    public void alOcurrir(Evento evento, Pedido p) {
        String local = "[Restaurante " + p.solicitud().restaurante().nombre() + "] ";
        switch (evento) {
            case CREADO -> salida.accept(local + "Nuevo pedido #" + p.id() + " (" + p.cantidadPlatos() + " platos)");
            case CONFIRMADO -> salida.accept(local + "Pedido #" + p.id() + " confirmado: a preparar");
            case CANCELADO -> salida.accept(local + "Pedido #" + p.id() + " cancelado");
            default -> { }
        }
    }
}

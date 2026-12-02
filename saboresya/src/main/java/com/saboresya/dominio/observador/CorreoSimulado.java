package com.saboresya.dominio.observador;

import com.saboresya.dominio.pedido.Pedido;
import java.util.function.Consumer;

public final class CorreoSimulado implements ObservadorPedido {

    private final Consumer<String> salida;

    public CorreoSimulado(Consumer<String> salida) {
        this.salida = salida;
    }

    @Override
    public void alOcurrir(Evento evento, Pedido p) {
        switch (evento) {
            case PAGADO -> salida.accept("[Correo al cliente] Pago recibido por $" + p.cobro().total()
                    + " (ref " + p.referenciaPago() + ") del pedido #" + p.id());
            case CANCELADO -> salida.accept("[Correo al cliente] Tu pedido #" + p.id() + " fue cancelado");
            case ENTREGADO -> salida.accept("[Correo al cliente] Tu pedido #" + p.id() + " fue entregado. Buen provecho");
            default -> { }
        }
    }
}

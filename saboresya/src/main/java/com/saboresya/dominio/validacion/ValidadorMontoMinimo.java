package com.saboresya.dominio.validacion;

import com.saboresya.dominio.error.SolicitudInvalidaException;
import com.saboresya.dominio.pedido.SolicitudPedido;

public final class ValidadorMontoMinimo extends Validador {

    private final int minimo;

    public ValidadorMontoMinimo(int minimo) {
        this.minimo = minimo;
    }

    @Override
    protected void comprobar(SolicitudPedido s) {
        if (s.subtotal() < minimo) {
            throw new SolicitudInvalidaException("El valor de los platos (" + s.subtotal()
                    + ") no alcanza el monto minimo de " + minimo);
        }
    }
}

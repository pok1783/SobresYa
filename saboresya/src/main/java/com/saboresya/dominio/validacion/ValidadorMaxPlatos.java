package com.saboresya.dominio.validacion;

import com.saboresya.dominio.error.SolicitudInvalidaException;
import com.saboresya.dominio.pedido.SolicitudPedido;

public final class ValidadorMaxPlatos extends Validador {

    private final int maximo;

    public ValidadorMaxPlatos(int maximo) {
        this.maximo = maximo;
    }

    @Override
    protected void comprobar(SolicitudPedido s) {
        if (s.cantidadPlatos() > maximo) {
            throw new SolicitudInvalidaException("Un pedido admite maximo " + maximo + " platos (pidio " + s.cantidadPlatos() + ")");
        }
    }
}

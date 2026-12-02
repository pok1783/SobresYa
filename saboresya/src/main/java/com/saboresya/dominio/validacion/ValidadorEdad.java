package com.saboresya.dominio.validacion;

import com.saboresya.dominio.error.SolicitudInvalidaException;
import com.saboresya.dominio.pedido.SolicitudPedido;

/** Solo actua si el pedido incluye productos restringidos (licor). */
public final class ValidadorEdad extends Validador {

    private final int edadMinima;

    public ValidadorEdad(int edadMinima) {
        this.edadMinima = edadMinima;
    }

    @Override
    protected void comprobar(SolicitudPedido s) {
        if (!s.tieneRestringidos()) {
            return;
        }
        if (s.edad() == null) {
            throw new SolicitudInvalidaException("El pedido incluye productos restringidos: indique la edad del cliente");
        }
        if (s.edad() < edadMinima) {
            throw new SolicitudInvalidaException("Los productos restringidos son para mayores de " + edadMinima + " anos");
        }
    }
}

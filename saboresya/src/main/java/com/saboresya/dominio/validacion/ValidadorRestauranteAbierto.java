package com.saboresya.dominio.validacion;

import com.saboresya.dominio.error.ConflictoException;
import com.saboresya.dominio.pedido.SolicitudPedido;
import java.time.Clock;
import java.time.LocalTime;

public final class ValidadorRestauranteAbierto extends Validador {

    private final Clock reloj;

    public ValidadorRestauranteAbierto(Clock reloj) {
        this.reloj = reloj;
    }

    @Override
    protected void comprobar(SolicitudPedido s) {
        if (!s.restaurante().estaAbierto(LocalTime.now(reloj))) {
            throw new ConflictoException("El restaurante " + s.restaurante().nombre()
                    + " esta cerrado (horario " + s.restaurante().horario() + ")");
        }
    }
}

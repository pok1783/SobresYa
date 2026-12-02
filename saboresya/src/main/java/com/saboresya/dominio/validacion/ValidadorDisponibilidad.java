package com.saboresya.dominio.validacion;

import com.saboresya.dominio.error.ConflictoException;
import com.saboresya.dominio.pedido.LineaPedido;
import com.saboresya.dominio.pedido.SolicitudPedido;

public final class ValidadorDisponibilidad extends Validador {

    @Override
    protected void comprobar(SolicitudPedido s) {
        for (LineaPedido linea : s.lineas()) {
            if (!linea.plato().disponible()) {
                throw new ConflictoException("El plato '" + linea.plato().nombre() + "' no esta disponible");
            }
        }
    }
}

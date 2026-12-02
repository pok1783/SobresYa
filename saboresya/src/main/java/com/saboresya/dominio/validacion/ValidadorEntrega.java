package com.saboresya.dominio.validacion;

import com.saboresya.dominio.pedido.SolicitudPedido;

/** Delega en el tipo de entrega elegido (direccion obligatoria, limite de carga...). */
public final class ValidadorEntrega extends Validador {

    @Override
    protected void comprobar(SolicitudPedido s) {
        s.entrega().validar(s.cantidadPlatos(), s.direccion());
    }
}

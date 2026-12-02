package com.saboresya.dominio.pedido;

/** Estado final: no permite ninguna accion. */
final class EstadoCancelado implements EstadoPedido {
    @Override public String nombre() { return "CANCELADO"; }
}

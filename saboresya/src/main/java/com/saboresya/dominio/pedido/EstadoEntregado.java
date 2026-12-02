package com.saboresya.dominio.pedido;

/** Estado final: no permite ninguna accion. */
final class EstadoEntregado implements EstadoPedido {
    @Override public String nombre() { return "ENTREGADO"; }
}

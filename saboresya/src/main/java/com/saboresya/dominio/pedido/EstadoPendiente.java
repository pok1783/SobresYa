package com.saboresya.dominio.pedido;

import com.saboresya.dominio.pago.PasarelaPago;

/** Recien creado. Pagar lo confirma automaticamente. */
final class EstadoPendiente implements EstadoPedido {
    @Override public String nombre() { return "PENDIENTE"; }

    @Override public void confirmar(Pedido p) { p.cambiarEstado(new EstadoConfirmado()); }

    @Override public void cancelar(Pedido p) { p.cambiarEstado(new EstadoCancelado()); }

    @Override
    public void pagar(Pedido p, PasarelaPago pasarela, String medioPago) {
        p.cobrar(pasarela, medioPago);
        p.cambiarEstado(new EstadoConfirmado());
    }
}

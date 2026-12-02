package com.saboresya.dominio.pedido;

import com.saboresya.dominio.error.ConflictoException;
import com.saboresya.dominio.pago.PasarelaPago;

/** Confirmado (pagado o por pagar contra entrega). Aun se puede cancelar o entregar. */
final class EstadoConfirmado implements EstadoPedido {
    @Override public String nombre() { return "CONFIRMADO"; }

    @Override public void cancelar(Pedido p) { p.cambiarEstado(new EstadoCancelado()); }

    @Override public void entregar(Pedido p) { p.cambiarEstado(new EstadoEntregado()); }

    @Override
    public void pagar(Pedido p, PasarelaPago pasarela, String medioPago) {
        if (p.pagado()) {
            throw new ConflictoException("El pedido " + p.id() + " ya fue pagado");
        }
        p.cobrar(pasarela, medioPago);
    }
}

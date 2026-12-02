package com.saboresya.dominio.pedido;

import com.saboresya.dominio.error.ConflictoException;
import com.saboresya.dominio.pago.PasarelaPago;

/**
 * Patron State: cada estado decide que transiciones permite. Por defecto toda accion esta prohibida
 * (409); cada estado concreto sobreescribe solo lo que SI permite.
 */
public interface EstadoPedido {

    String nombre();

    default void confirmar(Pedido p) {
        throw new ConflictoException("No se puede confirmar un pedido en estado " + nombre());
    }

    default void cancelar(Pedido p) {
        throw new ConflictoException("No se puede cancelar un pedido en estado " + nombre());
    }

    default void entregar(Pedido p) {
        throw new ConflictoException("No se puede entregar un pedido en estado " + nombre());
    }

    default void pagar(Pedido p, PasarelaPago pasarela, String medioPago) {
        throw new ConflictoException("No se puede pagar un pedido en estado " + nombre());
    }
}

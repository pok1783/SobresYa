package com.saboresya.dominio.pedido;

import com.saboresya.dominio.adicion.ItemPedido;
import com.saboresya.dominio.restaurante.Plato;

/** Un plato pedido (ya decorado con sus adiciones) y la cantidad. */
public record LineaPedido(Plato plato, ItemPedido item, int cantidad) {

    public int total() {
        return item.precio() * cantidad;
    }
}

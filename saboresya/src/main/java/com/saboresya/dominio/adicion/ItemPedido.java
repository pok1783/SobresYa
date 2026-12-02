package com.saboresya.dominio.adicion;

/** Componente del patron Decorator: algo que tiene descripcion y precio (un plato, con o sin adiciones). */
public interface ItemPedido {
    String descripcion();

    int precio();
}

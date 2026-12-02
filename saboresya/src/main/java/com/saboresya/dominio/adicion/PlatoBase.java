package com.saboresya.dominio.adicion;

import com.saboresya.dominio.restaurante.Plato;

/** Componente concreto: el plato sin adiciones. */
public final class PlatoBase implements ItemPedido {

    private final Plato plato;

    public PlatoBase(Plato plato) {
        this.plato = plato;
    }

    @Override
    public String descripcion() {
        return plato.nombre();
    }

    @Override
    public int precio() {
        return plato.precioBase();
    }
}

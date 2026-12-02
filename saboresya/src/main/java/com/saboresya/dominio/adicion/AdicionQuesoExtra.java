package com.saboresya.dominio.adicion;

public final class AdicionQuesoExtra extends Adicion {

    public AdicionQuesoExtra(ItemPedido envuelto) {
        super(envuelto);
    }

    @Override
    protected String nombreAdicion() {
        return "queso extra";
    }

    @Override
    protected int costoAdicion() {
        return 3000;
    }
}

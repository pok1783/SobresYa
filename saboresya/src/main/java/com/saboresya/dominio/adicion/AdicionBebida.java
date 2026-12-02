package com.saboresya.dominio.adicion;

public final class AdicionBebida extends Adicion {

    public AdicionBebida(ItemPedido envuelto) {
        super(envuelto);
    }

    @Override
    protected String nombreAdicion() {
        return "bebida";
    }

    @Override
    protected int costoAdicion() {
        return 4000;
    }
}

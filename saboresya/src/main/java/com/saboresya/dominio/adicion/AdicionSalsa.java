package com.saboresya.dominio.adicion;

public final class AdicionSalsa extends Adicion {

    public AdicionSalsa(ItemPedido envuelto) {
        super(envuelto);
    }

    @Override
    protected String nombreAdicion() {
        return "salsa";
    }

    @Override
    protected int costoAdicion() {
        return 1500;
    }
}

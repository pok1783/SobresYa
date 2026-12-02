package com.saboresya.dominio.adicion;

public final class AdicionPapas extends Adicion {

    public AdicionPapas(ItemPedido envuelto) {
        super(envuelto);
    }

    @Override
    protected String nombreAdicion() {
        return "porcion de papas";
    }

    @Override
    protected int costoAdicion() {
        return 6000;
    }
}

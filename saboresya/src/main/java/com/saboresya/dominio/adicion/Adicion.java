package com.saboresya.dominio.adicion;

/** Decorador base: envuelve otro ItemPedido y le suma nombre y costo. Se pueden apilar sin limite. */
public abstract class Adicion implements ItemPedido {

    protected final ItemPedido envuelto;

    protected Adicion(ItemPedido envuelto) {
        this.envuelto = envuelto;
    }

    protected abstract String nombreAdicion();

    protected abstract int costoAdicion();

    @Override
    public String descripcion() {
        return envuelto.descripcion() + " + " + nombreAdicion();
    }

    @Override
    public int precio() {
        return envuelto.precio() + costoAdicion();
    }
}

package com.saboresya.dominio.entrega;

import com.saboresya.dominio.error.SolicitudInvalidaException;

public final class EntregaBicicleta extends EntregaADomicilio {
    private static final int MAX_PLATOS = 4;

    @Override public String tipo() { return "BICICLETA"; }
    @Override public int costo() { return 3000; }
    @Override public int minutosEstimados() { return 45; }

    @Override
    protected void validarCarga(int cantidadPlatos) {
        if (cantidadPlatos > MAX_PLATOS) {
            throw new SolicitudInvalidaException("La bicicleta transporta maximo " + MAX_PLATOS + " platos");
        }
    }
}

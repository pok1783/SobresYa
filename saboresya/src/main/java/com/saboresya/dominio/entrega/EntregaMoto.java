package com.saboresya.dominio.entrega;

public final class EntregaMoto extends EntregaADomicilio {
    @Override public String tipo() { return "MOTO"; }
    @Override public int costo() { return 5000; }
    @Override public int minutosEstimados() { return 30; }
}

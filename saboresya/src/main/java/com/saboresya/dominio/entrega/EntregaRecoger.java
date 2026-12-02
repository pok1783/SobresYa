package com.saboresya.dominio.entrega;

/** El cliente recoge en el local: sin costo ni direccion. */
public final class EntregaRecoger implements Entrega {
    @Override public String tipo() { return "RECOGER"; }
    @Override public int costo() { return 0; }
    @Override public int minutosEstimados() { return 20; }
    @Override public void validar(int cantidadPlatos, String direccion) { /* sin reglas */ }
}

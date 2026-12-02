package com.saboresya.dominio.entrega;

/** Producto del Factory Method: cada tipo de entrega tiene costo, tiempo y reglas propias. */
public interface Entrega {
    String tipo();

    int costo();

    int minutosEstimados();

    /** Lanza SolicitudInvalidaException si el pedido no cumple las reglas de este tipo de entrega. */
    void validar(int cantidadPlatos, String direccion);
}

package com.saboresya.dominio.entrega;

import com.saboresya.dominio.error.SolicitudInvalidaException;

/** Base de las entregas que salen del local: exigen direccion y dejan un gancho para limites de carga. */
public abstract class EntregaADomicilio implements Entrega {

    @Override
    public final void validar(int cantidadPlatos, String direccion) {
        if (direccion == null || direccion.isBlank()) {
            throw new SolicitudInvalidaException("La entrega " + tipo() + " requiere una direccion");
        }
        validarCarga(cantidadPlatos);
    }

    protected void validarCarga(int cantidadPlatos) {
        // por defecto sin limite
    }
}

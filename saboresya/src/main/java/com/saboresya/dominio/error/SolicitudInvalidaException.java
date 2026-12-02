package com.saboresya.dominio.error;

/** 400: los datos del cliente incumplen una regla. */
public class SolicitudInvalidaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}

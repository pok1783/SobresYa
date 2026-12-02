package com.saboresya.dominio.error;

/** 409: la accion choca con el estado actual del recurso. */
public class ConflictoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}

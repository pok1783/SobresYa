package com.saboresya.dominio.error;

/** 404: el recurso pedido no existe. */
public class RecursoNoEncontradoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

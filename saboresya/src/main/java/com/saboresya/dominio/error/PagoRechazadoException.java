package com.saboresya.dominio.error;

/** 402: la pasarela de pago rechazo el cobro. */
public class PagoRechazadoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public PagoRechazadoException(String mensaje) {
        super(mensaje);
    }
}

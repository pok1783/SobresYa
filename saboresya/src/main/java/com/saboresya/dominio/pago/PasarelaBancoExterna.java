package com.saboresya.dominio.pago;

/**
 * Simula la libreria de un banco que NO podemos modificar (el "adaptado"): pide el valor en
 * centavos, la divisa aparte, usa codigos de respuesta de texto ("00" = aprobada) y otros nombres.
 */
public final class PasarelaBancoExterna {

    public record RespuestaBanco(String codigoRespuesta, String descripcion, String idTransaccion) {
    }

    public RespuestaBanco procesarTransaccion(String numeroOrden, long valorCentavos, String divisa, String instrumento) {
        if (instrumento != null && instrumento.toUpperCase().contains("SIN_FONDOS")) {
            return new RespuestaBanco("51", "Fondos insuficientes", null);
        }
        return new RespuestaBanco("00", "Aprobada", "TX-" + numeroOrden + "-" + (System.nanoTime() % 100000));
    }
}

package com.saboresya.dominio.pago;

/** Lo que NUESTRO sistema espera de una pasarela (interfaz objetivo del Adapter). */
public interface PasarelaPago {
    ResultadoPago cobrar(long idPedido, int totalPesos, String medioPago);
}

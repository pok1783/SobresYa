package com.saboresya.web;

/** Cuerpo opcional de POST /api/pedidos/{id}/pago. Si no se manda, se usa "TARJETA". */
public record PagoRequest(String medioPago) {
}

package com.saboresya.web;

import java.util.List;

public record PedidoResponse(long id, String restaurante, String estado, boolean pagado, String referenciaPago,
                             String entrega, int minutosEstimados, String direccion, String tipoCliente,
                             List<LineaResponse> lineas, int subtotal, int envio, int descuento, int propina,
                             int total, String tarifa, String notas, String creadoEn) {

    public record LineaResponse(int platoId, String descripcion, int cantidad, int precioUnitario, int total) {
    }
}

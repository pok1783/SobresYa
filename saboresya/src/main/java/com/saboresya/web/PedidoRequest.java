package com.saboresya.web;

import java.util.List;

/** Cuerpo de POST /api/pedidos. Solo restauranteId, items y entrega son obligatorios. */
public record PedidoRequest(Integer restauranteId, List<ItemRequest> items, String entrega, String tipoCliente,
                            Boolean primerPedido, Integer edad, Integer propina, String notas, String direccion) {

    public record ItemRequest(Integer platoId, Integer cantidad, List<String> adiciones) {
    }
}

package com.saboresya.dominio.fachada;

import java.util.List;

/**
 * Lo que el cliente de la API manda para crear un pedido, en lenguaje del dominio (sin depender de la capa web).
 * Los campos son wrappers (Integer, Boolean) para poder detectar los que no llegaron.
 */
public record DatosPedido(Integer restauranteId, List<ItemSolicitado> items, String entrega, String tipoCliente,
                          Boolean primerPedido, Integer edad, Integer propina, String notas, String direccion) {

    public record ItemSolicitado(Integer platoId, Integer cantidad, List<String> adiciones) {
    }
}

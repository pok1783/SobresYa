package com.saboresya.web;

import java.util.Map;

public record ResumenResponse(int pedidosCreados, int pedidosConfirmados, int pedidosCancelados, int pedidosEntregados,
                              int pedidosPagados, int platosVendidos, int ingresos,
                              Map<String, Integer> pedidosPorRestaurante) {
}

package com.saboresya.dominio.observador;

import java.util.Map;

public record Resumen(int pedidosCreados, int pedidosConfirmados, int pedidosCancelados, int pedidosEntregados,
                      int pedidosPagados, int platosVendidos, int ingresos, Map<String, Integer> pedidosPorRestaurante) {
}

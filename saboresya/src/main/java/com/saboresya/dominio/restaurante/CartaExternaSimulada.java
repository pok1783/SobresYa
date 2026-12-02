package com.saboresya.dominio.restaurante;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Sujeto real del Proxy: simula el sistema externo del restaurante, que es lento. */
public final class CartaExternaSimulada implements ProveedorCarta {

    private final Map<Integer, List<Plato>> cartas;
    private final long latenciaMs;
    private final AtomicInteger consultas = new AtomicInteger();

    public CartaExternaSimulada(Map<Integer, List<Plato>> cartas, long latenciaMs) {
        this.cartas = cartas;
        this.latenciaMs = latenciaMs;
    }

    @Override
    public List<Plato> carta(int restauranteId) {
        consultas.incrementAndGet();
        try {
            Thread.sleep(latenciaMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return cartas.getOrDefault(restauranteId, List.of());
    }

    public int consultasRealizadas() {
        return consultas.get();
    }
}

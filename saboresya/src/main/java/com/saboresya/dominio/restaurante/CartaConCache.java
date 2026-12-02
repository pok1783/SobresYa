package com.saboresya.dominio.restaurante;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Patron Proxy (cache). Se ve igual que el proveedor real, pero solo lo consulta la primera vez
 * por restaurante. Si la carta cambia en el sistema externo, se llama a {@link #invalidar(int)}.
 */
public final class CartaConCache implements ProveedorCarta {

    private final ProveedorCarta real;
    private final Map<Integer, List<Plato>> cache = new ConcurrentHashMap<>();
    private final AtomicInteger aciertos = new AtomicInteger();

    public CartaConCache(ProveedorCarta real) {
        this.real = real;
    }

    @Override
    public List<Plato> carta(int restauranteId) {
        List<Plato> guardada = cache.get(restauranteId);
        if (guardada != null) {
            aciertos.incrementAndGet();
            return guardada;
        }
        List<Plato> nueva = real.carta(restauranteId);
        cache.put(restauranteId, nueva);
        return nueva;
    }

    public void invalidar(int restauranteId) {
        cache.remove(restauranteId);
    }

    public int aciertos() {
        return aciertos.get();
    }
}

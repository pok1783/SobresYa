package com.saboresya.dominio.pedido;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Patron Singleton (enum). Justificacion: el numero de pedido debe ser unico en toda la aplicacion;
 * si hubiera dos contadores se repetirian ids. Es lo unico global: monto minimo y demas
 * parametros NO son singleton, se inyectan por constructor.
 */
public enum ConsecutivoPedidos {
    INSTANCIA;

    private final AtomicLong contador = new AtomicLong(1000);

    public long siguiente() {
        return contador.incrementAndGet();
    }
}

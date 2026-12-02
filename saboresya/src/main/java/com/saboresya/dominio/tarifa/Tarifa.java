package com.saboresya.dominio.tarifa;

import com.saboresya.dominio.pedido.Cobro;
import com.saboresya.dominio.pedido.SolicitudPedido;

/** Patron Strategy: cada tarifa sabe si aplica a una solicitud y como calcular el cobro. */
public interface Tarifa {
    String nombre();

    boolean aplica(SolicitudPedido solicitud);

    Cobro calcular(SolicitudPedido solicitud);
}

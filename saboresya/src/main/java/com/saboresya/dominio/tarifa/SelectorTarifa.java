package com.saboresya.dominio.tarifa;

import com.saboresya.dominio.pedido.Cobro;
import com.saboresya.dominio.pedido.SolicitudPedido;
import java.util.Comparator;
import java.util.List;

/**
 * Contexto del Strategy: de las tarifas que aplican, cobra la mas barata para el cliente.
 * No hay if por tipo de cliente: una tarifa nueva es una clase y una linea en la configuracion.
 */
public final class SelectorTarifa {

    private final List<Tarifa> tarifas;

    public SelectorTarifa(List<Tarifa> tarifas) {
        this.tarifas = List.copyOf(tarifas);
    }

    public Cobro calcularMejor(SolicitudPedido solicitud) {
        return tarifas.stream()
                .filter(t -> t.aplica(solicitud))
                .map(t -> t.calcular(solicitud))
                .min(Comparator.comparingInt(Cobro::total))
                .orElseThrow(() -> new IllegalStateException("Ninguna tarifa aplica: registre TarifaNormal"));
    }
}

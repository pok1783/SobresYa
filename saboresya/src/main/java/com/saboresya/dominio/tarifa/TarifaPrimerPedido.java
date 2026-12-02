package com.saboresya.dominio.tarifa;

import com.saboresya.dominio.pedido.Cobro;
import com.saboresya.dominio.pedido.SolicitudPedido;

/** 15 % de descuento sobre los platos en el primer pedido del cliente. */
public final class TarifaPrimerPedido implements Tarifa {

    private static final int PORCENTAJE = 15;

    @Override public String nombre() { return "PRIMER_PEDIDO"; }
    @Override public boolean aplica(SolicitudPedido s) { return s.primerPedido(); }

    @Override
    public Cobro calcular(SolicitudPedido s) {
        return Cobro.de(nombre(), s, s.entrega().costo(), s.subtotal() * PORCENTAJE / 100);
    }
}

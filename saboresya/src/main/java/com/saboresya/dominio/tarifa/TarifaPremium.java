package com.saboresya.dominio.tarifa;

import com.saboresya.dominio.pedido.Cobro;
import com.saboresya.dominio.pedido.SolicitudPedido;

/** Suscriptor Premium: envio gratis y 5 % de descuento en los platos. */
public final class TarifaPremium implements Tarifa {

    private static final int PORCENTAJE = 5;

    @Override public String nombre() { return "PREMIUM"; }
    @Override public boolean aplica(SolicitudPedido s) { return "PREMIUM".equalsIgnoreCase(s.tipoCliente()); }
    @Override public Cobro calcular(SolicitudPedido s) { return Cobro.de(nombre(), s, 0, s.subtotal() * PORCENTAJE / 100); }
}

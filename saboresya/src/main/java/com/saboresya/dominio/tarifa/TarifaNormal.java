package com.saboresya.dominio.tarifa;

import com.saboresya.dominio.pedido.Cobro;
import com.saboresya.dominio.pedido.SolicitudPedido;

/** Siempre aplica: platos + envio completo. */
public final class TarifaNormal implements Tarifa {
    @Override public String nombre() { return "NORMAL"; }
    @Override public boolean aplica(SolicitudPedido s) { return true; }
    @Override public Cobro calcular(SolicitudPedido s) { return Cobro.de(nombre(), s, s.entrega().costo(), 0); }
}

package com.saboresya.dominio.tarifa;

import com.saboresya.dominio.pedido.Cobro;
import com.saboresya.dominio.pedido.SolicitudPedido;

/** Envio gratis cuando los platos alcanzan un monto. */
public final class TarifaEnvioGratis implements Tarifa {

    private final int montoDesde;

    public TarifaEnvioGratis(int montoDesde) {
        this.montoDesde = montoDesde;
    }

    @Override public String nombre() { return "ENVIO_GRATIS"; }
    @Override public boolean aplica(SolicitudPedido s) { return s.subtotal() >= montoDesde; }
    @Override public Cobro calcular(SolicitudPedido s) { return Cobro.de(nombre(), s, 0, 0); }
}

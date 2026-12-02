package com.saboresya.dominio.pedido;

/** Resultado de aplicar una tarifa: de donde sale el total. Valores en pesos. */
public record Cobro(String tarifa, int subtotal, int envio, int descuento, int propina, int total) {

    public static Cobro de(String tarifa, SolicitudPedido s, int envio, int descuento) {
        int subtotal = s.subtotal();
        return new Cobro(tarifa, subtotal, envio, descuento, s.propina(), subtotal + envio - descuento + s.propina());
    }
}

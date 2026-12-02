package com.saboresya.dominio.pedido;

import com.saboresya.dominio.entrega.Entrega;
import com.saboresya.dominio.restaurante.Restaurante;
import java.util.List;

/** Pedido ya armado pero todavia sin validar ni cobrar. Solo se crea con {@link PedidoBuilder}. */
public final class SolicitudPedido {

    private final Restaurante restaurante;
    private final List<LineaPedido> lineas;
    private final Entrega entrega;
    private final String tipoCliente;
    private final boolean primerPedido;
    private final Integer edad;
    private final int propina;
    private final String notas;
    private final String direccion;

    SolicitudPedido(PedidoBuilder b) {
        this.restaurante = b.restaurante;
        this.lineas = List.copyOf(b.lineas);
        this.entrega = b.entrega;
        this.tipoCliente = b.tipoCliente;
        this.primerPedido = b.primerPedido;
        this.edad = b.edad;
        this.propina = b.propina;
        this.notas = b.notas;
        this.direccion = b.direccion;
    }

    public Restaurante restaurante() { return restaurante; }
    public List<LineaPedido> lineas() { return lineas; }
    public Entrega entrega() { return entrega; }
    public String tipoCliente() { return tipoCliente; }
    public boolean primerPedido() { return primerPedido; }
    public Integer edad() { return edad; }
    public int propina() { return propina; }
    public String notas() { return notas; }
    public String direccion() { return direccion; }

    /** Valor de los platos con sus adiciones (sin envio, descuentos ni propina). */
    public int subtotal() {
        return lineas.stream().mapToInt(LineaPedido::total).sum();
    }

    public int cantidadPlatos() {
        return lineas.stream().mapToInt(LineaPedido::cantidad).sum();
    }

    public boolean tieneRestringidos() {
        return lineas.stream().anyMatch(l -> l.plato().restringido());
    }
}

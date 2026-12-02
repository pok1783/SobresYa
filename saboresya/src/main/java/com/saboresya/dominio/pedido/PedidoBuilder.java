package com.saboresya.dominio.pedido;

import com.saboresya.dominio.entrega.Entrega;
import com.saboresya.dominio.error.SolicitudInvalidaException;
import com.saboresya.dominio.restaurante.Restaurante;
import java.util.ArrayList;
import java.util.List;

/**
 * Patron Builder: un pedido tiene muchos datos y varios son opcionales (edad, propina, notas,
 * direccion). Sin el builder habria un constructor de 9 parametros con nulls por todos lados.
 */
public final class PedidoBuilder {

    Restaurante restaurante;
    final List<LineaPedido> lineas = new ArrayList<>();
    Entrega entrega;
    String tipoCliente = "OCASIONAL";
    boolean primerPedido;
    Integer edad;
    int propina;
    String notas = "";
    String direccion;

    public PedidoBuilder restaurante(Restaurante restaurante) { this.restaurante = restaurante; return this; }
    public PedidoBuilder agregarLinea(LineaPedido linea) { this.lineas.add(linea); return this; }
    public PedidoBuilder entrega(Entrega entrega) { this.entrega = entrega; return this; }
    public PedidoBuilder tipoCliente(String tipoCliente) { this.tipoCliente = tipoCliente; return this; }
    public PedidoBuilder primerPedido(boolean primerPedido) { this.primerPedido = primerPedido; return this; }
    public PedidoBuilder edad(Integer edad) { this.edad = edad; return this; }
    public PedidoBuilder propina(int propina) { this.propina = propina; return this; }
    public PedidoBuilder notas(String notas) { this.notas = notas == null ? "" : notas; return this; }
    public PedidoBuilder direccion(String direccion) { this.direccion = direccion; return this; }

    public SolicitudPedido build() {
        if (restaurante == null) {
            throw new SolicitudInvalidaException("El pedido necesita un restaurante");
        }
        if (lineas.isEmpty()) {
            throw new SolicitudInvalidaException("El pedido debe tener al menos un plato");
        }
        if (entrega == null) {
            throw new SolicitudInvalidaException("El pedido necesita un tipo de entrega");
        }
        if (propina < 0) {
            throw new SolicitudInvalidaException("La propina no puede ser negativa");
        }
        return new SolicitudPedido(this);
    }
}

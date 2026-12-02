package com.saboresya.dominio.pedido;

import com.saboresya.dominio.error.PagoRechazadoException;
import com.saboresya.dominio.pago.PasarelaPago;
import com.saboresya.dominio.pago.ResultadoPago;
import java.time.LocalDateTime;

/** Pedido creado. Su comportamiento depende del estado actual (patron State). */
public final class Pedido {

    private final long id;
    private final SolicitudPedido solicitud;
    private final Cobro cobro;
    private final LocalDateTime creadoEn;
    private EstadoPedido estado = new EstadoPendiente();
    private boolean pagado;
    private String referenciaPago;

    public Pedido(long id, SolicitudPedido solicitud, Cobro cobro, LocalDateTime creadoEn) {
        this.id = id;
        this.solicitud = solicitud;
        this.cobro = cobro;
        this.creadoEn = creadoEn;
    }

    public long id() { return id; }
    public SolicitudPedido solicitud() { return solicitud; }
    public Cobro cobro() { return cobro; }
    public LocalDateTime creadoEn() { return creadoEn; }
    public String estado() { return estado.nombre(); }
    public boolean pagado() { return pagado; }
    public String referenciaPago() { return referenciaPago; }
    public int cantidadPlatos() { return solicitud.cantidadPlatos(); }

    public void confirmar() { estado.confirmar(this); }
    public void cancelar() { estado.cancelar(this); }
    public void entregar() { estado.entregar(this); }
    public void pagar(PasarelaPago pasarela, String medioPago) { estado.pagar(this, pasarela, medioPago); }

    // Solo los estados (mismo paquete) pueden mover el pedido.
    void cambiarEstado(EstadoPedido nuevo) {
        this.estado = nuevo;
    }

    void cobrar(PasarelaPago pasarela, String medioPago) {
        ResultadoPago r = pasarela.cobrar(id, cobro.total(), medioPago);
        if (!r.aprobado()) {
            throw new PagoRechazadoException("Pago rechazado: " + r.mensaje());
        }
        this.pagado = true;
        this.referenciaPago = r.referencia();
    }
}

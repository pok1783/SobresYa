package com.saboresya.web;

import com.saboresya.dominio.fachada.ServicioPedidos;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** F2 a F5. Controlador delgado: traduce HTTP a una llamada a la fachada y el resultado a DTO. */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final ServicioPedidos servicio;

    public PedidoController(ServicioPedidos servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(@RequestBody PedidoRequest request) {
        return Mapeador.aRespuesta(servicio.crearPedido(Mapeador.aDatos(request)));
    }

    @GetMapping("/{id}")
    public PedidoResponse consultar(@PathVariable long id) {
        return Mapeador.aRespuesta(servicio.consultar(id));
    }

    @PostMapping("/{id}/confirmar")
    public PedidoResponse confirmar(@PathVariable long id) {
        return Mapeador.aRespuesta(servicio.confirmar(id));
    }

    @PostMapping("/{id}/cancelar")
    public PedidoResponse cancelar(@PathVariable long id) {
        return Mapeador.aRespuesta(servicio.cancelar(id));
    }

    @PostMapping("/{id}/entregar")
    public PedidoResponse entregar(@PathVariable long id) {
        return Mapeador.aRespuesta(servicio.entregar(id));
    }

    @PostMapping("/{id}/pago")
    public PedidoResponse pagar(@PathVariable long id, @RequestBody(required = false) PagoRequest request) {
        return Mapeador.aRespuesta(servicio.pagar(id, request == null ? null : request.medioPago()));
    }
}

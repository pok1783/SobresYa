package com.saboresya.web;

import com.saboresya.dominio.fachada.ServicioPedidos;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** F6: resumen alimentado por el Observer del dominio. */
@RestController
@RequestMapping("/api/resumen")
public class ResumenController {

    private final ServicioPedidos servicio;

    public ResumenController(ServicioPedidos servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ResumenResponse resumen() {
        return Mapeador.aRespuesta(servicio.resumen());
    }
}

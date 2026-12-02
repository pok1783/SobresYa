package com.saboresya.web;

import com.saboresya.dominio.fachada.ServicioPedidos;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** F1: restaurantes y carta. */
@RestController
@RequestMapping("/api/restaurantes")
public class RestauranteController {

    private final ServicioPedidos servicio;

    public RestauranteController(ServicioPedidos servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<RestauranteResponse> listar() {
        return servicio.restaurantes().stream()
                .map(r -> Mapeador.aRespuesta(r, servicio.estaAbierto(r)))
                .toList();
    }

    @GetMapping("/{id}/carta")
    public List<PlatoResponse> carta(@PathVariable int id) {
        return servicio.carta(id).stream().map(Mapeador::aRespuesta).toList();
    }
}

package com.saboresya.web;

import com.saboresya.dominio.fachada.DatosPedido;
import com.saboresya.dominio.observador.Resumen;
import com.saboresya.dominio.pedido.Cobro;
import com.saboresya.dominio.pedido.Pedido;
import com.saboresya.dominio.restaurante.Plato;
import com.saboresya.dominio.restaurante.Restaurante;
import java.util.List;

/** Convierte entre los DTO de la capa web y los objetos del dominio. No tiene logica de negocio. */
final class Mapeador {

    private Mapeador() {
    }

    static DatosPedido aDatos(PedidoRequest r) {
        if (r == null) {
            return null;
        }
        List<DatosPedido.ItemSolicitado> items = r.items() == null ? null
                : r.items().stream()
                        .map(i -> i == null ? null : new DatosPedido.ItemSolicitado(i.platoId(), i.cantidad(), i.adiciones()))
                        .toList();
        return new DatosPedido(r.restauranteId(), items, r.entrega(), r.tipoCliente(), r.primerPedido(), r.edad(),
                r.propina(), r.notas(), r.direccion());
    }

    static PedidoResponse aRespuesta(Pedido p) {
        Cobro c = p.cobro();
        List<PedidoResponse.LineaResponse> lineas = p.solicitud().lineas().stream()
                .map(l -> new PedidoResponse.LineaResponse(l.plato().id(), l.item().descripcion(), l.cantidad(),
                        l.item().precio(), l.total()))
                .toList();
        return new PedidoResponse(p.id(), p.solicitud().restaurante().nombre(), p.estado(), p.pagado(),
                p.referenciaPago(), p.solicitud().entrega().tipo(), p.solicitud().entrega().minutosEstimados(),
                p.solicitud().direccion(), p.solicitud().tipoCliente(), lineas, c.subtotal(), c.envio(),
                c.descuento(), c.propina(), c.total(), c.tarifa(), p.solicitud().notas(), p.creadoEn().toString());
    }

    static RestauranteResponse aRespuesta(Restaurante r, boolean abierto) {
        return new RestauranteResponse(r.id(), r.nombre(), r.zona(), r.horario(), abierto);
    }

    static PlatoResponse aRespuesta(Plato p) {
        return new PlatoResponse(p.id(), p.nombre(), p.precioBase(), p.restringido(), p.disponible());
    }

    static ResumenResponse aRespuesta(Resumen r) {
        return new ResumenResponse(r.pedidosCreados(), r.pedidosConfirmados(), r.pedidosCancelados(),
                r.pedidosEntregados(), r.pedidosPagados(), r.platosVendidos(), r.ingresos(), r.pedidosPorRestaurante());
    }
}

package com.saboresya.dominio.pedido;

import java.util.Optional;

/** Puerto de persistencia: el dominio solo conoce esta interfaz (listo para el bonus con base de datos). */
public interface RepositorioPedidos {
    void guardar(Pedido pedido);

    Optional<Pedido> buscar(long id);
}

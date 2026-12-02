package com.saboresya.dominio.pedido;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class RepositorioPedidosMemoria implements RepositorioPedidos {

    private final Map<Long, Pedido> pedidos = new ConcurrentHashMap<>();

    @Override
    public void guardar(Pedido pedido) {
        pedidos.put(pedido.id(), pedido);
    }

    @Override
    public Optional<Pedido> buscar(long id) {
        return Optional.ofNullable(pedidos.get(id));
    }
}

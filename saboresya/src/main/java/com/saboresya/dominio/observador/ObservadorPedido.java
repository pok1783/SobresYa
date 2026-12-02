package com.saboresya.dominio.observador;

import com.saboresya.dominio.pedido.Pedido;

/** Patron Observer: quien quiera enterarse de lo que pasa con un pedido implementa esta interfaz. */
public interface ObservadorPedido {
    void alOcurrir(Evento evento, Pedido pedido);
}

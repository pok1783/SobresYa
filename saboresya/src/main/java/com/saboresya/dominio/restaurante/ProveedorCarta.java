package com.saboresya.dominio.restaurante;

import java.util.List;

/** Sujeto comun del patron Proxy: tanto el sistema externo real como su cache lo implementan. */
public interface ProveedorCarta {
    List<Plato> carta(int restauranteId);
}

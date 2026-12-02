package com.saboresya.dominio.restaurante;

/** Un producto de la carta. {@code restringido} = solo mayores de edad (licor). */
public record Plato(int id, String nombre, int precioBase, boolean restringido, boolean disponible) {
}

package com.saboresya.dominio.restaurante;

import java.time.LocalTime;

/** Negocio con horario de atencion y zona de cobertura. La carta se consulta aparte (ProveedorCarta). */
public record Restaurante(int id, String nombre, String zona, LocalTime apertura, LocalTime cierre) {

    /** Soporta horarios que cruzan la medianoche (por ejemplo 18:00 - 02:00). */
    public boolean estaAbierto(LocalTime hora) {
        if (apertura.isBefore(cierre)) {
            return !hora.isBefore(apertura) && hora.isBefore(cierre);
        }
        return !hora.isBefore(apertura) || hora.isBefore(cierre);
    }

    public String horario() {
        return apertura + " - " + cierre;
    }
}

package com.saboresya.dominio.entrega;

import com.saboresya.dominio.error.SolicitudInvalidaException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Patron Factory Method con registro de creadores: el cliente pide "MOTO" y recibe una Entrega
 * sin conocer la clase concreta. Un tipo nuevo (dron) = una clase + una linea de registro.
 */
public final class FabricaEntregas {

    private final Map<String, CreadorEntrega> creadores = new LinkedHashMap<>();

    public FabricaEntregas registrar(String clave, CreadorEntrega creador) {
        creadores.put(clave.trim().toUpperCase(), creador);
        return this;
    }

    public Entrega crear(String clave) {
        CreadorEntrega creador = clave == null ? null : creadores.get(clave.trim().toUpperCase());
        if (creador == null) {
            throw new SolicitudInvalidaException("Tipo de entrega desconocido: " + clave + ". Opciones: " + creadores.keySet());
        }
        return creador.crear();
    }
}

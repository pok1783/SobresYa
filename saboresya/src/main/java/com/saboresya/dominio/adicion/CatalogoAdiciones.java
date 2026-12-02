package com.saboresya.dominio.adicion;

import com.saboresya.dominio.error.SolicitudInvalidaException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * Registro de adiciones disponibles. Cada clave apunta a "como envolver un ItemPedido".
 * Agregar una adicion nueva = una clase Adicion + una linea de registro en la configuracion.
 */
public final class CatalogoAdiciones {

    private final Map<String, UnaryOperator<ItemPedido>> adiciones = new LinkedHashMap<>();

    public CatalogoAdiciones registrar(String clave, UnaryOperator<ItemPedido> envoltorio) {
        adiciones.put(clave.trim().toLowerCase(), envoltorio);
        return this;
    }

    public ItemPedido aplicar(String clave, ItemPedido item) {
        UnaryOperator<ItemPedido> envoltorio = clave == null ? null : adiciones.get(clave.trim().toLowerCase());
        if (envoltorio == null) {
            throw new SolicitudInvalidaException("Adicion desconocida: " + clave + ". Opciones: " + adiciones.keySet());
        }
        return envoltorio.apply(item);
    }
}

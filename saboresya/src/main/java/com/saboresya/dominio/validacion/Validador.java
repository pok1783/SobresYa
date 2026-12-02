package com.saboresya.dominio.validacion;

import com.saboresya.dominio.pedido.SolicitudPedido;

/**
 * Patron Chain of Responsibility: cada eslabon revisa una regla y pasa la solicitud al siguiente.
 * Si una regla falla lanza la excepcion y la cadena se corta. Se puede reordenar o ampliar al armarla.
 */
public abstract class Validador {

    private Validador siguiente;

    public final void validar(SolicitudPedido solicitud) {
        comprobar(solicitud);
        if (siguiente != null) {
            siguiente.validar(solicitud);
        }
    }

    protected abstract void comprobar(SolicitudPedido solicitud);

    private Validador encadenar(Validador proximo) {
        this.siguiente = proximo;
        return proximo;
    }

    /** Arma la cadena en el orden recibido y devuelve el primer eslabon. */
    public static Validador cadena(Validador primero, Validador... resto) {
        Validador actual = primero;
        for (Validador v : resto) {
            actual = actual.encadenar(v);
        }
        return primero;
    }
}

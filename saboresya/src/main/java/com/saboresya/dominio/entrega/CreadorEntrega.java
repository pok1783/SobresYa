package com.saboresya.dominio.entrega;

/** El "factory method": sabe crear un tipo concreto de Entrega. Se usa con referencias como EntregaMoto::new. */
@FunctionalInterface
public interface CreadorEntrega {
    Entrega crear();
}

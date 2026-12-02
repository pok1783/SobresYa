package com.saboresya.dominio.pago;

/**
 * Patron Adapter: traduce nuestra interfaz (pesos, boolean) al formato del banco (centavos,
 * codigo de texto). Si cambiamos de banco, solo se escribe otro adaptador; el dominio no se entera.
 */
public final class AdaptadorPasarela implements PasarelaPago {

    private final PasarelaBancoExterna banco;

    public AdaptadorPasarela(PasarelaBancoExterna banco) {
        this.banco = banco;
    }

    @Override
    public ResultadoPago cobrar(long idPedido, int totalPesos, String medioPago) {
        PasarelaBancoExterna.RespuestaBanco r =
                banco.procesarTransaccion("SY-" + idPedido, totalPesos * 100L, "COP", medioPago);
        return new ResultadoPago("00".equals(r.codigoRespuesta()), r.idTransaccion(), r.descripcion());
    }
}

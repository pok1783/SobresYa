package com.saboresya.web;

import com.saboresya.dominio.error.ConflictoException;
import com.saboresya.dominio.error.PagoRechazadoException;
import com.saboresya.dominio.error.RecursoNoEncontradoException;
import com.saboresya.dominio.error.SolicitudInvalidaException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Traduce las excepciones del dominio al codigo HTTP correcto con el cuerpo {"error": "..."}.
 * Extiende ResponseEntityExceptionHandler para que los errores propios de Spring (JSON ilegible,
 * ruta inexistente, metodo no permitido) tengan el mismo formato.
 */
@RestControllerAdvice
public class ManejadorErrores extends ResponseEntityExceptionHandler {

    private static final Logger LOG = Logger.getLogger(ManejadorErrores.class.getName());

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Object> noEncontrado(RecursoNoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<Object> invalida(SolicitudInvalidaException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Object> conflicto(ConflictoException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(PagoRechazadoException.class)
    public ResponseEntity<Object> pagoRechazado(PagoRechazadoException e) {
        return responder(HttpStatus.PAYMENT_REQUIRED, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> inesperado(Exception e) {
        LOG.log(Level.SEVERE, "Error inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    /** Errores que Spring detecta antes de llegar al controlador. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        String mensaje;
        if (ex instanceof HttpMessageNotReadableException) {
            mensaje = "El cuerpo debe ser un JSON valido con los tipos correctos";
        } else if (ex instanceof TypeMismatchException tipo) {
            mensaje = "El parametro '" + tipo.getPropertyName() + "' tiene un formato invalido";
        } else {
            HttpStatus estado = HttpStatus.resolve(statusCode.value());
            mensaje = estado == null ? "Error" : estado.getReasonPhrase();
        }
        return ResponseEntity.status(statusCode).headers(headers).body(Map.of("error", mensaje));
    }

    private ResponseEntity<Object> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("error", mensaje));
    }
}

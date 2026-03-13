package mx.utvt.evaluaciondocente.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Para violaciones de reglas de negocio → HTTP 400
// Ejemplos:
//   - Estudiante ya evaluó a ese docente
//   - Cuestionario sin preguntas suficientes
//   - Correo duplicado
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {

    private final String codigoError;

    // Constructor con mensaje y código de error interno
    // Ejemplo: new BusinessException("El estudiante ya evaluó a este docente",
    //                                "EVALUACION_DUPLICADA")
    public BusinessException(String mensaje, String codigoError) {
        super(mensaje);
        this.codigoError = codigoError;
    }

    // Constructor solo con mensaje
    public BusinessException(String mensaje) {
        super(mensaje);
        this.codigoError = "BUSINESS_ERROR";
    }

    public String getCodigoError() { return codigoError; }
}
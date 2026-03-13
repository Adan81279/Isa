package mx.utvt.evaluaciondocente.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Cuando un recurso no se encuentra → HTTP 404
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    private final String recurso;
    private final String campo;
    private final Object valor;

    // Constructor con recurso, campo y valor buscado
    // Ejemplo: new ResourceNotFoundException("Estudiante", "id", 5L)
    // Genera: "Estudiante no encontrado con id: 5"
    public ResourceNotFoundException(String recurso, String campo, Object valor) {
        super(String.format("%s no encontrado con %s: %s", recurso, campo, valor));
        this.recurso = recurso;
        this.campo = campo;
        this.valor = valor;
    }

    // Constructor con mensaje directo
    public ResourceNotFoundException(String mensaje) {
        super(mensaje);
        this.recurso = null;
        this.campo = null;
        this.valor = null;
    }

    public String getRecurso() { return recurso; }
    public String getCampo()   { return campo; }
    public Object getValor()   { return valor; }
}
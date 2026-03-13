package mx.utvt.evaluaciondocente.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponseDTO(

        // Código HTTP: 400, 404, 500, etc.
        int status,

        // Mensaje principal del error
        String mensaje,

        // Ruta donde ocurrió el error
        String ruta,

        // Errores de validación campo por campo (puede ser null)
        Map<String, String> erroresValidacion,

        LocalDateTime timestamp
) {}

package mx.utvt.evaluaciondocente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RespuestaDTO(

        // ID de la pregunta que se está respondiendo
        @NotNull(message = "El ID de la pregunta es obligatorio")
        Long preguntaId,

        // Valor elegido: número (escala) o texto (opción múltiple)
        @NotBlank(message = "El valor de respuesta es obligatorio")
        String valorRespuesta,

        // Puntaje obtenido en esta pregunta
        @NotNull(message = "El puntaje obtenido es obligatorio")
        Integer puntajeObtenido
) {}
package mx.utvt.evaluaciondocente.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record EvaluacionRequestDTO(

        @NotNull(message = "El ID del estudiante es obligatorio")
        Long estudianteId,

        @NotNull(message = "El ID del docente es obligatorio")
        Long docenteId,

        @NotNull(message = "El ID del cuestionario es obligatorio")
        Long cuestionarioId,

        // Comentario general del estudiante — requerido por especificación
        @NotNull(message = "El comentario general es obligatorio")
        @Size(min = 10, message = "El comentario debe tener al menos 10 caracteres")
        String comentarioGeneral,

        // Lista de respuestas a cada pregunta del cuestionario
        @NotNull(message = "Las respuestas son obligatorias")
        @Size(min = 1, message = "Debe responder al menos una pregunta")
        List<RespuestaDTO> respuestas
) {}
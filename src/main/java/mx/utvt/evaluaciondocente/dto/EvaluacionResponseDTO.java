package mx.utvt.evaluaciondocente.dto;

import mx.utvt.evaluaciondocente.enums.EstadoEvaluacion;

import java.time.LocalDateTime;
import java.util.List;

public record EvaluacionResponseDTO(
        Long id,
        Double puntajeFinal,
        Double puntajeMaximo,

        // Porcentaje calculado: (puntajeFinal / puntajeMaximo) * 100
        Double porcentaje,

        String comentarioGeneral,
        EstadoEvaluacion estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaCompletado,

        // Datos resumidos del estudiante
        EstudianteResponseDTO estudiante,

        // Datos resumidos del docente
        DocenteResponseDTO docente,

        // Nombre del cuestionario usado
        String tituloCuestionario,

        // Detalle de cada respuesta dada
        List<RespuestaDTO> respuestas
) {}
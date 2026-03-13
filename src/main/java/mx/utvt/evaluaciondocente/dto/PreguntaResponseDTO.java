package mx.utvt.evaluaciondocente.dto;

import mx.utv.evaluaciondocente.enums.TipoPregunta;

public record PreguntaResponseDTO(
        Long id,
        String textoPregunta,
        TipoPregunta tipoPregunta,
        String opcionesRespuesta,
        Integer puntajeMaximo,
        Integer orden
) {}
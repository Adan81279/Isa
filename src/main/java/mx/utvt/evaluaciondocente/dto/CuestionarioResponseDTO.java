package mx.utvt.evaluaciondocente.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CuestionarioResponseDTO(
        Long id,
        String titulo,
        String descripcion,
        LocalDateTime fechaCreacion,
        Boolean activo,
        List<PreguntaResponseDTO> preguntas
) {}
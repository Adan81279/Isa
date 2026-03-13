package mx.utvt.evaluaciondocente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CuestionarioRequestDTO(

        @NotBlank(message = "El título es obligatorio")
        String titulo,

        String descripcion,

        // Mínimo 3 preguntas requeridas por el sistema
        @NotNull(message = "Las preguntas son obligatorias")
        @Size(min = 3, message = "El cuestionario debe tener al menos 3 preguntas")
        List<PreguntaRequestDTO> preguntas
) {}
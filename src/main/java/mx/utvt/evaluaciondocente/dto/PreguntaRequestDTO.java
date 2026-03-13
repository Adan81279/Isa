package mx.utvt.evaluaciondocente.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import mx.utv.evaluaciondocente.enums.TipoPregunta;

public record PreguntaRequestDTO(

        @NotBlank(message = "El texto de la pregunta es obligatorio")
        String textoPregunta,

        @NotNull(message = "El tipo de pregunta es obligatorio")
        TipoPregunta tipoPregunta,

        // Opciones separadas por coma: "Nunca,A veces,Siempre"
        // Requerido solo si tipoPregunta = OPCION_MULTIPLE
        String opcionesRespuesta,

        @Min(value = 1, message = "El puntaje máximo debe ser al menos 1")
        @Max(value = 10, message = "El puntaje máximo no puede ser mayor a 10")
        Integer puntajeMaximo,

        @Min(value = 1, message = "El orden debe ser al menos 1")
        Integer orden
) {}
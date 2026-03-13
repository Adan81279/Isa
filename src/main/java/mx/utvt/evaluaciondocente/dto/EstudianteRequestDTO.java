package mx.utvt.evaluaciondocente.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EstudianteRequestDTO(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        String apellido,

        @Email(message = "El correo no tiene formato válido")
        @NotBlank(message = "El correo es obligatorio")
        String correo,

        @NotBlank(message = "La matrícula es obligatoria")
        String matricula,

        @NotBlank(message = "El grupo es obligatorio")
        String grupo
) {}
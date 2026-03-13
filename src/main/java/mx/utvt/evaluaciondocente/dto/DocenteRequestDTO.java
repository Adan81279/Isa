package mx.utvt.evaluaciondocente.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record DocenteRequestDTO(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        String apellido,

        @Email(message = "El correo no tiene formato válido")
        @NotBlank(message = "El correo es obligatorio")
        String correo,

        @NotBlank(message = "El número de empleado es obligatorio")
        String numeroEmpleado,

        @NotBlank(message = "La materia es obligatoria")
        String materia
) {}
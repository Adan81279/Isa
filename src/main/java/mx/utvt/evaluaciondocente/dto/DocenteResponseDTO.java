package mx.utvt.evaluaciondocente.dto;

public record DocenteResponseDTO(
        Long id,
        String nombre,
        String apellido,
        String correo,
        String numeroEmpleado,
        String materia
) {}
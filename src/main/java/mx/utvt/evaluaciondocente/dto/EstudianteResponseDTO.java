package mx.utvt.evaluaciondocente.dto;

public record EstudianteResponseDTO(
        Long id,
        String nombre,
        String apellido,
        String correo,
        String matricula,
        String grupo
) {}
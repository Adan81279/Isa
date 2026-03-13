package mx.utvt.evaluaciondocente.service;

import mx.utvt.evaluaciondocente.dto.EstudianteRequestDTO;
import mx.utvt.evaluaciondocente.dto.EstudianteResponseDTO;

import java.util.List;

public interface EstudianteService {
    EstudianteResponseDTO crear(EstudianteRequestDTO dto);
    EstudianteResponseDTO obtenerPorId(Long id);
    List<EstudianteResponseDTO> obtenerTodos();
    EstudianteResponseDTO actualizar(Long id, EstudianteRequestDTO dto);
    void eliminar(Long id);
    List<EstudianteResponseDTO> buscarPorNombre(String nombre);
    List<EstudianteResponseDTO> obtenerPorGrupo(String grupo);
}
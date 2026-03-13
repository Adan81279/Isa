package mx.utvt.evaluaciondocente.service;

import mx.utvt.evaluaciondocente.dto.CuestionarioRequestDTO;
import mx.utvt.evaluaciondocente.dto.CuestionarioResponseDTO;

import java.util.List;

public interface CuestionarioService {
    CuestionarioResponseDTO crear(CuestionarioRequestDTO dto);
    CuestionarioResponseDTO obtenerPorId(Long id);
    List<CuestionarioResponseDTO> obtenerTodos();
    List<CuestionarioResponseDTO> obtenerActivos();
    CuestionarioResponseDTO actualizar(Long id, CuestionarioRequestDTO dto);
    void eliminar(Long id);
    CuestionarioResponseDTO activarDesactivar(Long id, boolean activo);
}
package mx.utvt.evaluaciondocente.service;

import mx.utvt.evaluaciondocente.dto.PreguntaRequestDTO;
import mx.utvt.evaluaciondocente.dto.PreguntaResponseDTO;

import java.util.List;

public interface PreguntaService {
    PreguntaResponseDTO crear(Long cuestionarioId, PreguntaRequestDTO dto);
    PreguntaResponseDTO obtenerPorId(Long id);
    List<PreguntaResponseDTO> obtenerPorCuestionario(Long cuestionarioId);
    PreguntaResponseDTO actualizar(Long id, PreguntaRequestDTO dto);
    void eliminar(Long id);
}
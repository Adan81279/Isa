package mx.utvt.evaluaciondocente.service;

import mx.utvt.evaluaciondocente.dto.EvaluacionRequestDTO;
import mx.utvt.evaluaciondocente.dto.EvaluacionResponseDTO;

import java.util.List;

public interface EvaluacionService {
    EvaluacionResponseDTO crear(EvaluacionRequestDTO dto);
    EvaluacionResponseDTO obtenerPorId(Long id);
    List<EvaluacionResponseDTO> obtenerTodas();
    List<EvaluacionResponseDTO> obtenerPorEstudiante(Long estudianteId);
    List<EvaluacionResponseDTO> obtenerPorDocente(Long docenteId);
    EvaluacionResponseDTO cancelar(Long id);
    void eliminar(Long id);
}
package mx.utvt.evaluaciondocente.service;

import mx.utvt.evaluaciondocente.dto.DocenteRequestDTO;
import mx.utvt.evaluaciondocente.dto.DocenteResponseDTO;

import java.util.List;

public interface DocenteService {
    DocenteResponseDTO crear(DocenteRequestDTO dto);
    DocenteResponseDTO obtenerPorId(Long id);
    List<DocenteResponseDTO> obtenerTodos();
    DocenteResponseDTO actualizar(Long id, DocenteRequestDTO dto);
    void eliminar(Long id);
    List<DocenteResponseDTO> buscarPorNombre(String nombre);
    List<DocenteResponseDTO> buscarPorMateria(String materia);
    Double obtenerPromedio(Long docenteId);
}
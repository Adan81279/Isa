package mx.utvt.evaluaciondocente.service.impl;

import mx.utvt.evaluaciondocente.dto.PreguntaRequestDTO;
import mx.utvt.evaluaciondocente.dto.PreguntaResponseDTO;
import mx.utvt.evaluaciondocente.entity.Cuestionario;
import mx.utvt.evaluaciondocente.entity.Pregunta;
import mx.utvt.evaluaciondocente.exception.BusinessException;
import mx.utvt.evaluaciondocente.exception.ResourceNotFoundException;
import mx.utvt.evaluaciondocente.mapper.PreguntaMapper;
import mx.utvt.evaluaciondocente.repository.CuestionarioRepository;
import mx.utvt.evaluaciondocente.repository.PreguntaRepository;
import mx.utvt.evaluaciondocente.service.PreguntaService;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PreguntaServiceImpl implements PreguntaService {

    private static final Logger log = LogManager.getLogger(PreguntaServiceImpl.class);

    private final PreguntaRepository preguntaRepository;
    private final CuestionarioRepository cuestionarioRepository;
    private final PreguntaMapper preguntaMapper;

    @Override
    @Transactional
    public PreguntaResponseDTO crear(Long cuestionarioId, PreguntaRequestDTO dto) {
        log.info("Agregando pregunta al cuestionario id: {}", cuestionarioId);

        Cuestionario cuestionario = cuestionarioRepository.findById(cuestionarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuestionario", "id", cuestionarioId));

        // Validar que el cuestionario esté activo
        if (!cuestionario.getActivo()) {
            throw new BusinessException(
                    "No se pueden agregar preguntas a un cuestionario inactivo",
                    "CUESTIONARIO_INACTIVO"
            );
        }

        // Validar orden duplicado en el mismo cuestionario
        if (preguntaRepository.existsByCuestionarioIdAndOrden(
                cuestionarioId, dto.orden())) {
            throw new BusinessException(
                    "Ya existe una pregunta con el orden " + dto.orden()
                            + " en este cuestionario",
                    "ORDEN_DUPLICADO"
            );
        }

        Pregunta pregunta = preguntaMapper.toEntity(dto);
        pregunta.setCuestionario(cuestionario);

        Pregunta guardada = preguntaRepository.save(pregunta);
        log.info("Pregunta creada con id: {}", guardada.getId());

        return preguntaMapper.toResponseDTO(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public PreguntaResponseDTO obtenerPorId(Long id) {
        return preguntaMapper.toResponseDTO(
                preguntaRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Pregunta", "id", id))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PreguntaResponseDTO> obtenerPorCuestionario(Long cuestionarioId) {
        log.debug("Obteniendo preguntas del cuestionario id: {}", cuestionarioId);

        if (!cuestionarioRepository.existsById(cuestionarioId)) {
            throw new ResourceNotFoundException("Cuestionario", "id", cuestionarioId);
        }

        return preguntaMapper.toResponseDTOList(
                preguntaRepository.findByCuestionarioIdOrderByOrdenAsc(cuestionarioId)
        );
    }

    @Override
    @Transactional
    public PreguntaResponseDTO actualizar(Long id, PreguntaRequestDTO dto) {
        log.info("Actualizando pregunta con id: {}", id);

        Pregunta entity = preguntaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pregunta", "id", id));

        // Validar orden duplicado excluyendo la misma pregunta
        boolean ordenExiste = preguntaRepository
                .existsByCuestionarioIdAndOrden(
                        entity.getCuestionario().getId(), dto.orden());

        if (ordenExiste && !entity.getOrden().equals(dto.orden())) {
            throw new BusinessException(
                    "Ya existe una pregunta con el orden " + dto.orden()
                            + " en este cuestionario",
                    "ORDEN_DUPLICADO"
            );
        }

        preguntaMapper.updateEntityFromDTO(dto, entity);
        Pregunta actualizada = preguntaRepository.save(entity);

        log.info("Pregunta actualizada con id: {}", actualizada.getId());
        return preguntaMapper.toResponseDTO(actualizada);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando pregunta con id: {}", id);

        Pregunta pregunta = preguntaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pregunta", "id", id));

        // Verificar que queden al menos 3 preguntas tras eliminar
        long totalPreguntas = preguntaRepository
                .countByCuestionarioId(pregunta.getCuestionario().getId());

        if (totalPreguntas <= 3) {
            throw new BusinessException(
                    "No se puede eliminar: el cuestionario debe tener mínimo 3 preguntas",
                    "MINIMO_PREGUNTAS"
            );
        }

        preguntaRepository.deleteById(id);
        log.info("Pregunta eliminada con id: {}", id);
    }
}
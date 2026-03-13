package mx.utvt.evaluaciondocente.service.impl;

import mx.utvt.evaluaciondocente.dto.CuestionarioRequestDTO;
import mx.utvt.evaluaciondocente.dto.CuestionarioResponseDTO;
import mx.utvt.evaluaciondocente.dto.PreguntaRequestDTO;
import mx.utvt.evaluaciondocente.entity.Cuestionario;
import mx.utvt.evaluaciondocente.entity.Pregunta;
import mx.utvt.evaluaciondocente.exception.BusinessException;
import mx.utvt.evaluaciondocente.exception.ResourceNotFoundException;
import mx.utvt.evaluaciondocente.mapper.CuestionarioMapper;
import mx.utvt.evaluaciondocente.mapper.PreguntaMapper;
import mx.utvt.evaluaciondocente.repository.CuestionarioRepository;
import mx.utvt.evaluaciondocente.service.CuestionarioService;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CuestionarioServiceImpl implements CuestionarioService {

    private static final Logger log = LogManager.getLogger(CuestionarioServiceImpl.class);

    private final CuestionarioRepository cuestionarioRepository;
    private final CuestionarioMapper cuestionarioMapper;
    private final PreguntaMapper preguntaMapper;

    @Override
    @Transactional
    public CuestionarioResponseDTO crear(CuestionarioRequestDTO dto) {
        log.info("Creando cuestionario: {}", dto.titulo());

        // Validar título duplicado
        if (cuestionarioRepository.existsByTituloIgnoreCase(dto.titulo())) {
            throw new BusinessException(
                    "Ya existe un cuestionario con el título: " + dto.titulo(),
                    "TITULO_DUPLICADO"
            );
        }

        // Validar mínimo 3 preguntas
        if (dto.preguntas() == null || dto.preguntas().size() < 3) {
            throw new BusinessException(
                    "El cuestionario debe tener al menos 3 preguntas",
                    "PREGUNTAS_INSUFICIENTES"
            );
        }

        // Crear entidad cuestionario
        Cuestionario cuestionario = cuestionarioMapper.toEntity(dto);
        cuestionario.setActivo(true);

        // Mapear y asignar cada pregunta al cuestionario
        List<Pregunta> preguntas = dto.preguntas().stream()
                .map(preguntaDTO -> {
                    Pregunta pregunta = preguntaMapper.toEntity(preguntaDTO);
                    // Asignamos la relación bidireccional manualmente
                    pregunta.setCuestionario(cuestionario);
                    return pregunta;
                })
                .toList();

        cuestionario.setPreguntas(preguntas);

        Cuestionario guardado = cuestionarioRepository.save(cuestionario);
        log.info("Cuestionario creado con id: {}", guardado.getId());

        return cuestionarioMapper.toResponseDTO(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public CuestionarioResponseDTO obtenerPorId(Long id) {
        log.debug("Buscando cuestionario con id: {}", id);

        return cuestionarioMapper.toResponseDTO(
                cuestionarioRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Cuestionario", "id", id))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuestionarioResponseDTO> obtenerTodos() {
        return cuestionarioMapper.toResponseDTOList(
                cuestionarioRepository.findAll()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuestionarioResponseDTO> obtenerActivos() {
        return cuestionarioMapper.toResponseDTOList(
                cuestionarioRepository.findByActivoTrue()
        );
    }

    @Override
    @Transactional
    public CuestionarioResponseDTO actualizar(Long id, CuestionarioRequestDTO dto) {
        log.info("Actualizando cuestionario con id: {}", id);

        Cuestionario entity = cuestionarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuestionario", "id", id));

        // Validar título duplicado excluyendo el mismo
        cuestionarioRepository.findAll().stream()
                .filter(c -> c.getTitulo().equalsIgnoreCase(dto.titulo())
                        && !c.getId().equals(id))
                .findFirst()
                .ifPresent(c -> { throw new BusinessException(
                        "Ya existe un cuestionario con el título: " + dto.titulo(),
                        "TITULO_DUPLICADO");
                });

        // Validar mínimo 3 preguntas
        if (dto.preguntas() == null || dto.preguntas().size() < 3) {
            throw new BusinessException(
                    "El cuestionario debe tener al menos 3 preguntas",
                    "PREGUNTAS_INSUFICIENTES"
            );
        }

        // Actualizar campos básicos
        cuestionarioMapper.updateEntityFromDTO(dto, entity);

        // Limpiar y reasignar preguntas
        entity.getPreguntas().clear();
        List<Pregunta> nuevasPreguntas = dto.preguntas().stream()
                .map(preguntaDTO -> {
                    Pregunta pregunta = preguntaMapper.toEntity(preguntaDTO);
                    pregunta.setCuestionario(entity);
                    return pregunta;
                })
                .toList();

        entity.getPreguntas().addAll(nuevasPreguntas);

        Cuestionario actualizado = cuestionarioRepository.save(entity);
        log.info("Cuestionario actualizado con id: {}", actualizado.getId());

        return cuestionarioMapper.toResponseDTO(actualizado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando cuestionario con id: {}", id);

        // Validar que no tenga evaluaciones antes de eliminar
        Long totalEvaluaciones = cuestionarioRepository
                .contarEvaluacionesPorCuestionario(id);

        if (totalEvaluaciones > 0) {
            throw new BusinessException(
                    "No se puede eliminar el cuestionario porque tiene "
                            + totalEvaluaciones + " evaluación(es) asociada(s)",
                    "CUESTIONARIO_CON_EVALUACIONES"
            );
        }

        if (!cuestionarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cuestionario", "id", id);
        }

        cuestionarioRepository.deleteById(id);
        log.info("Cuestionario eliminado con id: {}", id);
    }

    @Override
    @Transactional
    public CuestionarioResponseDTO activarDesactivar(Long id, boolean activo) {
        log.info("{} cuestionario con id: {}",
                activo ? "Activando" : "Desactivando", id);

        Cuestionario entity = cuestionarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuestionario", "id", id));

        entity.setActivo(activo);
        return cuestionarioMapper.toResponseDTO(
                cuestionarioRepository.save(entity)
        );
    }
}
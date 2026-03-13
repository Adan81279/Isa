package mx.utvt.evaluaciondocente.service.impl;

import mx.utvt.evaluaciondocente.dto.EstudianteRequestDTO;
import mx.utvt.evaluaciondocente.dto.EstudianteResponseDTO;
import mx.utvt.evaluaciondocente.entity.Estudiante;
import mx.utvt.evaluaciondocente.exception.BusinessException;
import mx.utvt.evaluaciondocente.exception.ResourceNotFoundException;
import mx.utvt.evaluaciondocente.mapper.EstudianteMapper;
import mx.utvt.evaluaciondocente.repository.EstudianteRepository;
import mx.utvt.evaluaciondocente.service.EstudianteService;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstudianteServiceImpl implements EstudianteService {

    private static final Logger log = LogManager.getLogger(EstudianteServiceImpl.class);

    private final EstudianteRepository estudianteRepository;
    private final EstudianteMapper estudianteMapper;

    @Override
    @Transactional
    public EstudianteResponseDTO crear(EstudianteRequestDTO dto) {
        log.info("Creando estudiante con correo: {}", dto.correo());

        // Validar correo duplicado
        if (estudianteRepository.existsByCorreo(dto.correo())) {
            throw new BusinessException(
                    "Ya existe un estudiante con el correo: " + dto.correo(),
                    "CORREO_DUPLICADO"
            );
        }

        // Validar matrícula duplicada
        if (estudianteRepository.existsByMatricula(dto.matricula())) {
            throw new BusinessException(
                    "Ya existe un estudiante con la matrícula: " + dto.matricula(),
                    "MATRICULA_DUPLICADA"
            );
        }

        Estudiante entity = estudianteMapper.toEntity(dto);
        Estudiante guardado = estudianteRepository.save(entity);

        log.info("Estudiante creado con id: {}", guardado.getId());
        return estudianteMapper.toResponseDTO(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public EstudianteResponseDTO obtenerPorId(Long id) {
        log.debug("Buscando estudiante con id: {}", id);

        Estudiante entity = estudianteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Estudiante", "id", id));

        return estudianteMapper.toResponseDTO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudianteResponseDTO> obtenerTodos() {
        log.debug("Obteniendo todos los estudiantes");
        return estudianteMapper.toResponseDTOList(
                estudianteRepository.findAll()
        );
    }

    @Override
    @Transactional
    public EstudianteResponseDTO actualizar(Long id, EstudianteRequestDTO dto) {
        log.info("Actualizando estudiante con id: {}", id);

        Estudiante entity = estudianteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Estudiante", "id", id));

        // Validar correo duplicado (excluyendo al mismo estudiante)
        estudianteRepository.findByCorreo(dto.correo())
                .filter(e -> !e.getId().equals(id))
                .ifPresent(e -> { throw new BusinessException(
                        "Ya existe un estudiante con el correo: " + dto.correo(),
                        "CORREO_DUPLICADO");
                });

        // Validar matrícula duplicada (excluyendo al mismo estudiante)
        estudianteRepository.findByMatricula(dto.matricula())
                .filter(e -> !e.getId().equals(id))
                .ifPresent(e -> { throw new BusinessException(
                        "Ya existe un estudiante con la matrícula: " + dto.matricula(),
                        "MATRICULA_DUPLICADA");
                });

        estudianteMapper.updateEntityFromDTO(dto, entity);
        Estudiante actualizado = estudianteRepository.save(entity);

        log.info("Estudiante actualizado con id: {}", actualizado.getId());
        return estudianteMapper.toResponseDTO(actualizado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando estudiante con id: {}", id);

        if (!estudianteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Estudiante", "id", id);
        }

        estudianteRepository.deleteById(id);
        log.info("Estudiante eliminado con id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudianteResponseDTO> buscarPorNombre(String nombre) {
        log.debug("Buscando estudiantes por nombre: {}", nombre);
        return estudianteMapper.toResponseDTOList(
                estudianteRepository
                        .findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                                nombre, nombre)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudianteResponseDTO> obtenerPorGrupo(String grupo) {
        log.debug("Obteniendo estudiantes del grupo: {}", grupo);
        return estudianteMapper.toResponseDTOList(
                estudianteRepository.findByGrupo(grupo)
        );
    }
}
package mx.utvt.evaluaciondocente.service.impl;

import mx.utvt.evaluaciondocente.dto.DocenteRequestDTO;
import mx.utvt.evaluaciondocente.dto.DocenteResponseDTO;
import mx.utvt.evaluaciondocente.entity.Docente;
import mx.utvt.evaluaciondocente.exception.BusinessException;
import mx.utvt.evaluaciondocente.exception.ResourceNotFoundException;
import mx.utvt.evaluaciondocente.mapper.DocenteMapper;
import mx.utvt.evaluaciondocente.repository.DocenteRepository;
import mx.utvt.evaluaciondocente.service.DocenteService;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DocenteServiceImpl implements DocenteService {

    private static final Logger log = LogManager.getLogger(DocenteServiceImpl.class);

    private final DocenteRepository docenteRepository;
    private final DocenteMapper docenteMapper;

    @Override
    @Transactional
    public DocenteResponseDTO crear(DocenteRequestDTO dto) {
        log.info("Creando docente con correo: {}", dto.correo());

        if (docenteRepository.existsByCorreo(dto.correo())) {
            throw new BusinessException(
                    "Ya existe un docente con el correo: " + dto.correo(),
                    "CORREO_DUPLICADO"
            );
        }

        if (docenteRepository.existsByNumeroEmpleado(dto.numeroEmpleado())) {
            throw new BusinessException(
                    "Ya existe un docente con el número de empleado: "
                            + dto.numeroEmpleado(),
                    "NUMERO_EMPLEADO_DUPLICADO"
            );
        }

        Docente entity = docenteMapper.toEntity(dto);
        Docente guardado = docenteRepository.save(entity);

        log.info("Docente creado con id: {}", guardado.getId());
        return docenteMapper.toResponseDTO(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public DocenteResponseDTO obtenerPorId(Long id) {
        log.debug("Buscando docente con id: {}", id);

        return docenteMapper.toResponseDTO(
                docenteRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Docente", "id", id))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteResponseDTO> obtenerTodos() {
        log.debug("Obteniendo todos los docentes");
        return docenteMapper.toResponseDTOList(docenteRepository.findAll());
    }

    @Override
    @Transactional
    public DocenteResponseDTO actualizar(Long id, DocenteRequestDTO dto) {
        log.info("Actualizando docente con id: {}", id);

        Docente entity = docenteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Docente", "id", id));

        docenteRepository.findByCorreo(dto.correo())
                .filter(d -> !d.getId().equals(id))
                .ifPresent(d -> { throw new BusinessException(
                        "Ya existe un docente con el correo: " + dto.correo(),
                        "CORREO_DUPLICADO");
                });

        docenteRepository.findByNumeroEmpleado(dto.numeroEmpleado())
                .filter(d -> !d.getId().equals(id))
                .ifPresent(d -> { throw new BusinessException(
                        "Ya existe un docente con el número de empleado: "
                                + dto.numeroEmpleado(),
                        "NUMERO_EMPLEADO_DUPLICADO");
                });

        docenteMapper.updateEntityFromDTO(dto, entity);
        Docente actualizado = docenteRepository.save(entity);

        log.info("Docente actualizado con id: {}", actualizado.getId());
        return docenteMapper.toResponseDTO(actualizado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando docente con id: {}", id);

        if (!docenteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Docente", "id", id);
        }

        docenteRepository.deleteById(id);
        log.info("Docente eliminado con id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteResponseDTO> buscarPorNombre(String nombre) {
        return docenteMapper.toResponseDTOList(
                docenteRepository
                        .findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                                nombre, nombre)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteResponseDTO> buscarPorMateria(String materia) {
        return docenteMapper.toResponseDTOList(
                docenteRepository.findByMateriaContainingIgnoreCase(materia)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Double obtenerPromedio(Long docenteId) {
        log.debug("Calculando promedio del docente id: {}", docenteId);

        if (!docenteRepository.existsById(docenteId)) {
            throw new ResourceNotFoundException("Docente", "id", docenteId);
        }

        Double promedio = docenteRepository
                .obtenerPromedioEvaluacionDocente(docenteId);

        return promedio != null ? promedio : 0.0;
    }
}
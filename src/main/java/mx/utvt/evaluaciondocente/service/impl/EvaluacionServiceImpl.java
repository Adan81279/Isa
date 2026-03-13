package mx.utvt.evaluaciondocente.service.impl;

import mx.utvt.evaluaciondocente.dto.EvaluacionRequestDTO;
import mx.utvt.evaluaciondocente.dto.EvaluacionResponseDTO;
import mx.utvt.evaluaciondocente.dto.RespuestaDTO;
import mx.utvt.evaluaciondocente.entity.*;
import mx.utvt.evaluaciondocente.enums.EstadoEvaluacion;
import mx.utvt.evaluaciondocente.exception.BusinessException;
import mx.utvt.evaluaciondocente.exception.ResourceNotFoundException;
import mx.utvt.evaluaciondocente.mapper.EvaluacionMapper;
import mx.utvt.evaluaciondocente.repository.*;
import mx.utvt.evaluaciondocente.service.EvaluacionService;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluacionServiceImpl implements EvaluacionService {

    private static final Logger log = LogManager.getLogger(EvaluacionServiceImpl.class);

    private final EvaluacionRepository       evaluacionRepository;
    private final EstudianteRepository       estudianteRepository;
    private final DocenteRepository          docenteRepository;
    private final CuestionarioRepository     cuestionarioRepository;
    private final PreguntaRepository         preguntaRepository;
    private final EvaluacionMapper           evaluacionMapper;

    @Override
    @Transactional
    public EvaluacionResponseDTO crear(EvaluacionRequestDTO dto) {
        log.info("Creando evaluación: estudiante={} → docente={}",
                dto.estudianteId(), dto.docenteId());

        // ── 1. Validar que los actores existan ──────────────────────────
        Estudiante estudiante = estudianteRepository
                .findById(dto.estudianteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Estudiante", "id", dto.estudianteId()));

        Docente docente = docenteRepository
                .findById(dto.docenteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Docente", "id", dto.docenteId()));

        Cuestionario cuestionario = cuestionarioRepository
                .findById(dto.cuestionarioId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuestionario", "id", dto.cuestionarioId()));

        // ── 2. Validar cuestionario activo ───────────────────────────────
        if (!cuestionario.getActivo()) {
            throw new BusinessException(
                    "El cuestionario seleccionado está inactivo",
                    "CUESTIONARIO_INACTIVO"
            );
        }

        // ── 3. Validar que el cuestionario tenga mínimo 3 preguntas ─────
        if (cuestionario.getPreguntas().size() < 3) {
            throw new BusinessException(
                    "El cuestionario debe tener al menos 3 preguntas para usarse",
                    "PREGUNTAS_INSUFICIENTES"
            );
        }

        // ── 4. Validar evaluación duplicada ──────────────────────────────
        if (evaluacionRepository.existsByEstudianteIdAndDocenteIdAndCuestionarioId(
                dto.estudianteId(), dto.docenteId(), dto.cuestionarioId())) {
            throw new BusinessException(
                    "El estudiante ya evaluó a este docente con este cuestionario",
                    "EVALUACION_DUPLICADA"
            );
        }

        // ── 5. Construir entidad Evaluacion ──────────────────────────────
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setEstudiante(estudiante);
        evaluacion.setDocente(docente);
        evaluacion.setCuestionario(cuestionario);
        evaluacion.setComentarioGeneral(dto.comentarioGeneral());
        evaluacion.setEstado(EstadoEvaluacion.PENDIENTE);

        // ── 6. Procesar respuestas y calcular puntaje ────────────────────
        List<RespuestaEvaluacion> respuestas = new ArrayList<>();
        int puntajeObtenidoTotal = 0;

        for (RespuestaDTO respuestaDTO : dto.respuestas()) {

            // Validar que la pregunta exista y pertenezca al cuestionario
            Pregunta pregunta = preguntaRepository
                    .findById(respuestaDTO.preguntaId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Pregunta", "id", respuestaDTO.preguntaId()));

            boolean perteneceAlCuestionario = cuestionario.getPreguntas()
                    .stream()
                    .anyMatch(p -> p.getId().equals(pregunta.getId()));

            if (!perteneceAlCuestionario) {
                throw new BusinessException(
                        "La pregunta id=" + pregunta.getId()
                                + " no pertenece al cuestionario seleccionado",
                        "PREGUNTA_NO_PERTENECE"
                );
            }

            // Validar que el puntaje no supere el máximo de la pregunta
            if (respuestaDTO.puntajeObtenido() > pregunta.getPuntajeMaximo()) {
                throw new BusinessException(
                        "El puntaje " + respuestaDTO.puntajeObtenido()
                                + " supera el máximo permitido ("
                                + pregunta.getPuntajeMaximo()
                                + ") para la pregunta id=" + pregunta.getId(),
                        "PUNTAJE_EXCEDIDO"
                );
            }

            // Construir respuesta individual
            RespuestaEvaluacion respuesta = new RespuestaEvaluacion();
            respuesta.setPregunta(pregunta);
            respuesta.setEvaluacion(evaluacion);
            respuesta.setValorRespuesta(respuestaDTO.valorRespuesta());
            respuesta.setPuntajeObtenido(respuestaDTO.puntajeObtenido());

            respuestas.add(respuesta);
            puntajeObtenidoTotal += respuestaDTO.puntajeObtenido();
        }

        // ── 7. Calcular puntaje máximo posible del cuestionario ──────────
        Integer puntajeMaximoPosible = preguntaRepository
                .obtenerPuntajeMaximoTotal(cuestionario.getId());

        // ── 8. Asignar puntajes y marcar como COMPLETADA ─────────────────
        evaluacion.setRespuestas(respuestas);
        evaluacion.setPuntajeFinal((double) puntajeObtenidoTotal);
        evaluacion.setPuntajeMaximo(puntajeMaximoPosible != null
                ? puntajeMaximoPosible.doubleValue() : 0.0);
        evaluacion.setEstado(EstadoEvaluacion.COMPLETADA);
        evaluacion.setFechaCompletado(LocalDateTime.now());

        Evaluacion guardada = evaluacionRepository.save(evaluacion);

        // ── 9. Calcular porcentaje y construir respuesta ─────────────────
        double porcentaje = calcularPorcentaje(
                guardada.getPuntajeFinal(),
                guardada.getPuntajeMaximo()
        );

        log.info("Evaluación completada id={} | Puntaje={}/{} | {}%",
                guardada.getId(),
                guardada.getPuntajeFinal(),
                guardada.getPuntajeMaximo(),
                String.format("%.1f", porcentaje));

        return construirResponseConPorcentaje(guardada, porcentaje);
    }

    @Override
    @Transactional(readOnly = true)
    public EvaluacionResponseDTO obtenerPorId(Long id) {
        Evaluacion evaluacion = evaluacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Evaluacion", "id", id));

        double porcentaje = calcularPorcentaje(
                evaluacion.getPuntajeFinal(),
                evaluacion.getPuntajeMaximo()
        );

        return construirResponseConPorcentaje(evaluacion, porcentaje);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionResponseDTO> obtenerTodas() {
        return evaluacionRepository.findAll()
                .stream()
                .map(e -> construirResponseConPorcentaje(e,
                        calcularPorcentaje(e.getPuntajeFinal(), e.getPuntajeMaximo())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionResponseDTO> obtenerPorEstudiante(Long estudianteId) {
        if (!estudianteRepository.existsById(estudianteId)) {
            throw new ResourceNotFoundException("Estudiante", "id", estudianteId);
        }

        return evaluacionRepository.findByEstudianteId(estudianteId)
                .stream()
                .map(e -> construirResponseConPorcentaje(e,
                        calcularPorcentaje(e.getPuntajeFinal(), e.getPuntajeMaximo())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluacionResponseDTO> obtenerPorDocente(Long docenteId) {
        if (!docenteRepository.existsById(docenteId)) {
            throw new ResourceNotFoundException("Docente", "id", docenteId);
        }

        return evaluacionRepository.findByDocenteId(docenteId)
                .stream()
                .map(e -> construirResponseConPorcentaje(e,
                        calcularPorcentaje(e.getPuntajeFinal(), e.getPuntajeMaximo())))
                .toList();
    }

    @Override
    @Transactional
    public EvaluacionResponseDTO cancelar(Long id) {
        log.info("Cancelando evaluación con id: {}", id);

        Evaluacion evaluacion = evaluacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Evaluacion", "id", id));

        if (evaluacion.getEstado() == EstadoEvaluacion.CANCELADA) {
            throw new BusinessException(
                    "La evaluación ya está cancelada",
                    "YA_CANCELADA"
            );
        }

        evaluacion.setEstado(EstadoEvaluacion.CANCELADA);
        Evaluacion cancelada = evaluacionRepository.save(evaluacion);

        return construirResponseConPorcentaje(cancelada,
                calcularPorcentaje(cancelada.getPuntajeFinal(),
                        cancelada.getPuntajeMaximo()));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando evaluación con id: {}", id);

        if (!evaluacionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Evaluacion", "id", id);
        }

        evaluacionRepository.deleteById(id);
        log.info("Evaluación eliminada con id: {}", id);
    }

    // ─────────────────────────────────────────────────────────────
    // MÉTODOS PRIVADOS DE APOYO
    // ─────────────────────────────────────────────────────────────

    // Calcula el porcentaje: (obtenido / máximo) * 100
    // Retorna 0 si el máximo es null o 0 para evitar división entre cero
    private double calcularPorcentaje(Double puntajeFinal, Double puntajeMaximo) {
        if (puntajeMaximo == null || puntajeMaximo == 0) return 0.0;
        return Math.round((puntajeFinal / puntajeMaximo) * 100.0 * 10.0) / 10.0;
    }

    // Construye el ResponseDTO inyectando el porcentaje calculado
    // (ya que MapStruct ignoró ese campo al mapearlo)
    private EvaluacionResponseDTO construirResponseConPorcentaje(
            Evaluacion evaluacion, double porcentaje) {

        EvaluacionResponseDTO base = evaluacionMapper.toResponseDTO(evaluacion);

        // Reconstruimos el record incluyendo el porcentaje calculado
        return new EvaluacionResponseDTO(
                base.id(),
                base.puntajeFinal(),
                base.puntajeMaximo(),
                porcentaje,
                base.comentarioGeneral(),
                base.estado(),
                base.fechaCreacion(),
                base.fechaCompletado(),
                base.estudiante(),
                base.docente(),
                base.tituloCuestionario(),
                base.respuestas()
        );
    }
}

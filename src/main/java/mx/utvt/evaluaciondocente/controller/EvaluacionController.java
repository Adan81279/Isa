package mx.utvt.evaluaciondocente.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.utvt.evaluaciondocente.dto.EvaluacionRequestDTO;
import mx.utvt.evaluaciondocente.dto.EvaluacionResponseDTO;
import mx.utvt.evaluaciondocente.service.EvaluacionService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluaciones")
@RequiredArgsConstructor
public class EvaluacionController {

    private static final Logger log = LogManager.getLogger(EvaluacionController.class);

    private final EvaluacionService evaluacionService;

    // ─────────────────────────────────────────────
    // POST /api/evaluaciones
    // Crear y completar una evaluación con puntaje
    // ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<EvaluacionResponseDTO> crear(
            @Valid @RequestBody EvaluacionRequestDTO dto) {

        log.info("POST /api/evaluaciones - estudiante={} evalúa docente={}",
                dto.estudianteId(), dto.docenteId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evaluacionService.crear(dto));
    }

    // ─────────────────────────────────────────────
    // GET /api/evaluaciones
    // Obtener todas las evaluaciones
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<EvaluacionResponseDTO>> obtenerTodas() {
        log.info("GET /api/evaluaciones - Obtener todas");
        return ResponseEntity.ok(evaluacionService.obtenerTodas());
    }

    // ─────────────────────────────────────────────
    // GET /api/evaluaciones/{id}
    // Obtener una evaluación por ID
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<EvaluacionResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        log.info("GET /api/evaluaciones/{}", id);
        return ResponseEntity.ok(evaluacionService.obtenerPorId(id));
    }

    // ─────────────────────────────────────────────
    // GET /api/evaluaciones/estudiante/{estudianteId}
    // Todas las evaluaciones hechas por un estudiante
    // ─────────────────────────────────────────────
    @GetMapping("/estudiante/{estudianteId}")
    public ResponseEntity<List<EvaluacionResponseDTO>> obtenerPorEstudiante(
            @PathVariable Long estudianteId) {

        log.info("GET /api/evaluaciones/estudiante/{}", estudianteId);
        return ResponseEntity.ok(
                evaluacionService.obtenerPorEstudiante(estudianteId));
    }

    // ─────────────────────────────────────────────
    // GET /api/evaluaciones/docente/{docenteId}
    // Todas las evaluaciones recibidas por un docente
    // ─────────────────────────────────────────────
    @GetMapping("/docente/{docenteId}")
    public ResponseEntity<List<EvaluacionResponseDTO>> obtenerPorDocente(
            @PathVariable Long docenteId) {

        log.info("GET /api/evaluaciones/docente/{}", docenteId);
        return ResponseEntity.ok(
                evaluacionService.obtenerPorDocente(docenteId));
    }

    // ─────────────────────────────────────────────
    // PATCH /api/evaluaciones/{id}/cancelar
    // Cancelar una evaluación
    // ─────────────────────────────────────────────
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<EvaluacionResponseDTO> cancelar(
            @PathVariable Long id) {

        log.info("PATCH /api/evaluaciones/{}/cancelar", id);
        return ResponseEntity.ok(evaluacionService.cancelar(id));
    }

    // ─────────────────────────────────────────────
    // DELETE /api/evaluaciones/{id}
    // Eliminar una evaluación
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/evaluaciones/{}", id);
        evaluacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
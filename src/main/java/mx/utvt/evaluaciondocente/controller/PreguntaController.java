package mx.utvt.evaluaciondocente.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.utvt.evaluaciondocente.dto.PreguntaRequestDTO;
import mx.utvt.evaluaciondocente.dto.PreguntaResponseDTO;
import mx.utvt.evaluaciondocente.service.PreguntaService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/preguntas")
@RequiredArgsConstructor
public class PreguntaController {

    private static final Logger log = LogManager.getLogger(PreguntaController.class);

    private final PreguntaService preguntaService;

    // ─────────────────────────────────────────────
    // POST /api/preguntas/cuestionario/{cuestionarioId}
    // Agregar una pregunta a un cuestionario existente
    // ─────────────────────────────────────────────
    @PostMapping("/cuestionario/{cuestionarioId}")
    public ResponseEntity<PreguntaResponseDTO> crear(
            @PathVariable Long cuestionarioId,
            @Valid @RequestBody PreguntaRequestDTO dto) {

        log.info("POST /api/preguntas/cuestionario/{} - Agregar pregunta",
                cuestionarioId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(preguntaService.crear(cuestionarioId, dto));
    }

    // ─────────────────────────────────────────────
    // GET /api/preguntas/{id}
    // Obtener una pregunta por ID
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<PreguntaResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        log.info("GET /api/preguntas/{}", id);
        return ResponseEntity.ok(preguntaService.obtenerPorId(id));
    }

    // ─────────────────────────────────────────────
    // GET /api/preguntas/cuestionario/{cuestionarioId}
    // Obtener todas las preguntas de un cuestionario
    // ─────────────────────────────────────────────
    @GetMapping("/cuestionario/{cuestionarioId}")
    public ResponseEntity<List<PreguntaResponseDTO>> obtenerPorCuestionario(
            @PathVariable Long cuestionarioId) {

        log.info("GET /api/preguntas/cuestionario/{}", cuestionarioId);
        return ResponseEntity.ok(
                preguntaService.obtenerPorCuestionario(cuestionarioId));
    }

    // ─────────────────────────────────────────────
    // PUT /api/preguntas/{id}
    // Actualizar una pregunta
    // ─────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<PreguntaResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PreguntaRequestDTO dto) {

        log.info("PUT /api/preguntas/{}", id);
        return ResponseEntity.ok(preguntaService.actualizar(id, dto));
    }

    // ─────────────────────────────────────────────
    // DELETE /api/preguntas/{id}
    // Eliminar una pregunta (mínimo 3 deben quedar)
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/preguntas/{}", id);
        preguntaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
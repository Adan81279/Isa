package mx.utvt.evaluaciondocente.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.utvt.evaluaciondocente.dto.CuestionarioRequestDTO;
import mx.utvt.evaluaciondocente.dto.CuestionarioResponseDTO;
import mx.utvt.evaluaciondocente.service.CuestionarioService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cuestionarios")
@RequiredArgsConstructor
public class CuestionarioController {

    private static final Logger log = LogManager.getLogger(CuestionarioController.class);

    private final CuestionarioService cuestionarioService;

    // ─────────────────────────────────────────────
    // POST /api/cuestionarios
    // Crear cuestionario con sus preguntas
    // ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<CuestionarioResponseDTO> crear(
            @Valid @RequestBody CuestionarioRequestDTO dto) {

        log.info("POST /api/cuestionarios - Crear cuestionario: {}", dto.titulo());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cuestionarioService.crear(dto));
    }

    // ─────────────────────────────────────────────
    // GET /api/cuestionarios
    // Obtener todos los cuestionarios
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<CuestionarioResponseDTO>> obtenerTodos() {
        log.info("GET /api/cuestionarios - Obtener todos");
        return ResponseEntity.ok(cuestionarioService.obtenerTodos());
    }

    // ─────────────────────────────────────────────
    // GET /api/cuestionarios/activos
    // Obtener solo los cuestionarios activos
    // ─────────────────────────────────────────────
    @GetMapping("/activos")
    public ResponseEntity<List<CuestionarioResponseDTO>> obtenerActivos() {
        log.info("GET /api/cuestionarios/activos");
        return ResponseEntity.ok(cuestionarioService.obtenerActivos());
    }

    // ─────────────────────────────────────────────
    // GET /api/cuestionarios/{id}
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<CuestionarioResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        log.info("GET /api/cuestionarios/{}", id);
        return ResponseEntity.ok(cuestionarioService.obtenerPorId(id));
    }

    // ─────────────────────────────────────────────
    // PUT /api/cuestionarios/{id}
    // Actualizar cuestionario y sus preguntas
    // ─────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<CuestionarioResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CuestionarioRequestDTO dto) {

        log.info("PUT /api/cuestionarios/{}", id);
        return ResponseEntity.ok(cuestionarioService.actualizar(id, dto));
    }

    // ─────────────────────────────────────────────
    // PATCH /api/cuestionarios/{id}/estado?activo=false
    // Activar o desactivar un cuestionario
    // ─────────────────────────────────────────────
    @PatchMapping("/{id}/estado")
    public ResponseEntity<CuestionarioResponseDTO> activarDesactivar(
            @PathVariable Long id,
            @RequestParam boolean activo) {

        log.info("PATCH /api/cuestionarios/{}/estado?activo={}", id, activo);
        return ResponseEntity.ok(
                cuestionarioService.activarDesactivar(id, activo));
    }

    // ─────────────────────────────────────────────
    // DELETE /api/cuestionarios/{id}
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/cuestionarios/{}", id);
        cuestionarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
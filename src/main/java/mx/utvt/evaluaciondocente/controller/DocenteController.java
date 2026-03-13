package mx.utvt.evaluaciondocente.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.utvt.evaluaciondocente.dto.DocenteRequestDTO;
import mx.utvt.evaluaciondocente.dto.DocenteResponseDTO;
import mx.utvt.evaluaciondocente.service.DocenteService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/docentes")
@RequiredArgsConstructor
public class DocenteController {

    private static final Logger log = LogManager.getLogger(DocenteController.class);

    private final DocenteService docenteService;

    // ─────────────────────────────────────────────
    // POST /api/docentes
    // ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<DocenteResponseDTO> crear(
            @Valid @RequestBody DocenteRequestDTO dto) {

        log.info("POST /api/docentes - Crear docente");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(docenteService.crear(dto));
    }

    // ─────────────────────────────────────────────
    // GET /api/docentes
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<DocenteResponseDTO>> obtenerTodos() {
        log.info("GET /api/docentes - Obtener todos");
        return ResponseEntity.ok(docenteService.obtenerTodos());
    }

    // ─────────────────────────────────────────────
    // GET /api/docentes/{id}
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<DocenteResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        log.info("GET /api/docentes/{}", id);
        return ResponseEntity.ok(docenteService.obtenerPorId(id));
    }

    // ─────────────────────────────────────────────
    // GET /api/docentes/buscar?nombre=Jorge
    // ─────────────────────────────────────────────
    @GetMapping("/buscar")
    public ResponseEntity<List<DocenteResponseDTO>> buscarPorNombre(
            @RequestParam String nombre) {

        log.info("GET /api/docentes/buscar?nombre={}", nombre);
        return ResponseEntity.ok(docenteService.buscarPorNombre(nombre));
    }

    // ─────────────────────────────────────────────
    // GET /api/docentes/materia?nombre=Desarrollo
    // ─────────────────────────────────────────────
    @GetMapping("/materia")
    public ResponseEntity<List<DocenteResponseDTO>> buscarPorMateria(
            @RequestParam String nombre) {

        log.info("GET /api/docentes/materia?nombre={}", nombre);
        return ResponseEntity.ok(docenteService.buscarPorMateria(nombre));
    }

    // ─────────────────────────────────────────────
    // GET /api/docentes/{id}/promedio
    // Obtener promedio de evaluaciones del docente
    // ─────────────────────────────────────────────
    @GetMapping("/{id}/promedio")
    public ResponseEntity<Double> obtenerPromedio(
            @PathVariable Long id) {

        log.info("GET /api/docentes/{}/promedio", id);
        return ResponseEntity.ok(docenteService.obtenerPromedio(id));
    }

    // ─────────────────────────────────────────────
    // PUT /api/docentes/{id}
    // ─────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<DocenteResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DocenteRequestDTO dto) {

        log.info("PUT /api/docentes/{}", id);
        return ResponseEntity.ok(docenteService.actualizar(id, dto));
    }

    // ─────────────────────────────────────────────
    // DELETE /api/docentes/{id}
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/docentes/{}", id);
        docenteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
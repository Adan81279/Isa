package mx.utvt.evaluaciondocente.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.utvt.evaluaciondocente.dto.EstudianteRequestDTO;
import mx.utvt.evaluaciondocente.dto.EstudianteResponseDTO;
import mx.utvt.evaluaciondocente.service.EstudianteService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
public class EstudianteController {

    private static final Logger log = LogManager.getLogger(EstudianteController.class);

    private final EstudianteService estudianteService;

    // ─────────────────────────────────────────────
    // POST /api/estudiantes
    // Crear un nuevo estudiante
    // ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<EstudianteResponseDTO> crear(
            @Valid @RequestBody EstudianteRequestDTO dto) {

        log.info("POST /api/estudiantes - Crear estudiante");
        EstudianteResponseDTO response = estudianteService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ─────────────────────────────────────────────
    // GET /api/estudiantes
    // Obtener todos los estudiantes
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<EstudianteResponseDTO>> obtenerTodos() {
        log.info("GET /api/estudiantes - Obtener todos");
        return ResponseEntity.ok(estudianteService.obtenerTodos());
    }

    // ─────────────────────────────────────────────
    // GET /api/estudiantes/{id}
    // Obtener un estudiante por ID
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<EstudianteResponseDTO> obtenerPorId(
            @PathVariable Long id) {

        log.info("GET /api/estudiantes/{} - Obtener por id", id);
        return ResponseEntity.ok(estudianteService.obtenerPorId(id));
    }

    // ─────────────────────────────────────────────
    // GET /api/estudiantes/buscar?nombre=Juan
    // Buscar estudiantes por nombre o apellido
    // ─────────────────────────────────────────────
    @GetMapping("/buscar")
    public ResponseEntity<List<EstudianteResponseDTO>> buscarPorNombre(
            @RequestParam String nombre) {

        log.info("GET /api/estudiantes/buscar?nombre={}", nombre);
        return ResponseEntity.ok(estudianteService.buscarPorNombre(nombre));
    }

    // ─────────────────────────────────────────────
    // GET /api/estudiantes/grupo/{grupo}
    // Obtener todos los estudiantes de un grupo
    // ─────────────────────────────────────────────
    @GetMapping("/grupo/{grupo}")
    public ResponseEntity<List<EstudianteResponseDTO>> obtenerPorGrupo(
            @PathVariable String grupo) {

        log.info("GET /api/estudiantes/grupo/{}", grupo);
        return ResponseEntity.ok(estudianteService.obtenerPorGrupo(grupo));
    }

    // ─────────────────────────────────────────────
    // PUT /api/estudiantes/{id}
    // Actualizar un estudiante existente
    // ─────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<EstudianteResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody EstudianteRequestDTO dto) {

        log.info("PUT /api/estudiantes/{} - Actualizar estudiante", id);
        return ResponseEntity.ok(estudianteService.actualizar(id, dto));
    }

    // ─────────────────────────────────────────────
    // DELETE /api/estudiantes/{id}
    // Eliminar un estudiante
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/estudiantes/{} - Eliminar estudiante", id);
        estudianteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
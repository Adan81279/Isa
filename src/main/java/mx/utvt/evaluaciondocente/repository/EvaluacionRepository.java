package mx.utvt.evaluaciondocente.repository;

import mx.utvt.evaluaciondocente.entity.Evaluacion;
import mx.utvt.evaluaciondocente.enums.EstadoEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {

    // Obtener todas las evaluaciones de un estudiante
    List<Evaluacion> findByEstudianteId(Long estudianteId);

    // Obtener todas las evaluaciones recibidas por un docente
    List<Evaluacion> findByDocenteId(Long docenteId);

    // Obtener evaluaciones por estado
    List<Evaluacion> findByEstado(EstadoEvaluacion estado);

    // Obtener evaluaciones de un docente con estado específico
    List<Evaluacion> findByDocenteIdAndEstado(Long docenteId, EstadoEvaluacion estado);

    // Verificar si un estudiante ya evaluó a un docente con un cuestionario
    boolean existsByEstudianteIdAndDocenteIdAndCuestionarioId(
            Long estudianteId, Long docenteId, Long cuestionarioId
    );

    // Obtener la evaluación específica de un estudiante a un docente
    Optional<Evaluacion> findByEstudianteIdAndDocenteId(
            Long estudianteId, Long docenteId
    );

    // Promedio del puntaje final de un docente en evaluaciones completadas
    @Query("""
            SELECT AVG(e.puntajeFinal) FROM Evaluacion e
            WHERE e.docente.id = :docenteId
            AND e.estado = 'COMPLETADA'
            """)
    Double promedioEvaluacionesPorDocente(@Param("docenteId") Long docenteId);

    // Obtener evaluaciones completadas con puntaje mayor a X
    @Query("""
            SELECT e FROM Evaluacion e
            WHERE e.estado = 'COMPLETADA'
            AND e.puntajeFinal >= :puntajeMinimo
            ORDER BY e.puntajeFinal DESC
            """)
    List<Evaluacion> findEvaluacionesConPuntajeMayorA(
            @Param("puntajeMinimo") Double puntajeMinimo
    );

    // Contar evaluaciones completadas por docente
    @Query("""
            SELECT COUNT(e) FROM Evaluacion e
            WHERE e.docente.id = :docenteId
            AND e.estado = 'COMPLETADA'
            """)
    Long contarEvaluacionesCompletadasPorDocente(
            @Param("docenteId") Long docenteId
    );
}
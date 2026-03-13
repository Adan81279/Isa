package mx.utvt.evaluaciondocente.repository;

import mx.utvt.evaluaciondocente.entity.RespuestaEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RespuestaEvaluacionRepository extends JpaRepository<RespuestaEvaluacion, Long> {

    // Obtener todas las respuestas de una evaluación
    List<RespuestaEvaluacion> findByEvaluacionId(Long evaluacionId);

    // Obtener todas las respuestas dadas a una pregunta específica
    List<RespuestaEvaluacion> findByPreguntaId(Long preguntaId);

    // Obtener la respuesta de una pregunta en una evaluación específica
    List<RespuestaEvaluacion> findByEvaluacionIdAndPreguntaId(
            Long evaluacionId, Long preguntaId
    );

    // Sumar el puntaje total obtenido en una evaluación
    @Query("""
            SELECT SUM(r.puntajeObtenido) FROM RespuestaEvaluacion r
            WHERE r.evaluacion.id = :evaluacionId
            """)
    Integer sumarPuntajePorEvaluacion(@Param("evaluacionId") Long evaluacionId);

    // Promedio de puntaje obtenido en una pregunta (en todas las evaluaciones)
    @Query("""
            SELECT AVG(r.puntajeObtenido) FROM RespuestaEvaluacion r
            WHERE r.pregunta.id = :preguntaId
            """)
    Double promedioPorPregunta(@Param("preguntaId") Long preguntaId);

    // Eliminar todas las respuestas de una evaluación
    void deleteByEvaluacionId(Long evaluacionId);
}

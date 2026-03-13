package mx.utvt.evaluaciondocente.repository;

import mx.utvt.evaluaciondocente.entity.Pregunta;
import mx.utv.evaluaciondocente.enums.TipoPregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    // Obtener todas las preguntas de un cuestionario ordenadas por su campo 'orden'
    List<Pregunta> findByCuestionarioIdOrderByOrdenAsc(Long cuestionarioId);

    // Filtrar preguntas de un cuestionario por tipo
    List<Pregunta> findByCuestionarioIdAndTipoPregunta(
            Long cuestionarioId, TipoPregunta tipoPregunta
    );

    // Contar preguntas de un cuestionario
    long countByCuestionarioId(Long cuestionarioId);

    // Verificar si ya existe una pregunta con ese orden en el cuestionario
    boolean existsByCuestionarioIdAndOrden(Long cuestionarioId, Integer orden);

    // Obtener el puntaje máximo total sumando todas las preguntas del cuestionario
    @Query("""
            SELECT SUM(p.puntajeMaximo) FROM Pregunta p
            WHERE p.cuestionario.id = :cuestionarioId
            """)
    Integer obtenerPuntajeMaximoTotal(
            @Param("cuestionarioId") Long cuestionarioId
    );

    // Eliminar todas las preguntas de un cuestionario
    void deleteByCuestionarioId(Long cuestionarioId);
}
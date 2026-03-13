package mx.utvt.evaluaciondocente.repository;

import mx.utvt.evaluaciondocente.entity.Cuestionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CuestionarioRepository extends JpaRepository<Cuestionario, Long> {

    // Obtener solo cuestionarios activos
    List<Cuestionario> findByActivoTrue();

    // Buscar por título (búsqueda parcial)
    List<Cuestionario> findByTituloContainingIgnoreCase(String titulo);

    // Verificar si ya existe un cuestionario con ese título
    boolean existsByTituloIgnoreCase(String titulo);

    // Obtener cuestionarios que tengan al menos N preguntas
    @Query("""
            SELECT c FROM Cuestionario c
            WHERE SIZE(c.preguntas) >= :minPreguntas
            AND c.activo = true
            """)
    List<Cuestionario> findCuestionariosConMinPreguntas(
            @Param("minPreguntas") int minPreguntas
    );

    // Contar cuántas evaluaciones se han realizado con un cuestionario
    @Query("""
            SELECT COUNT(ev) FROM Evaluacion ev
            WHERE ev.cuestionario.id = :cuestionarioId
            """)
    Long contarEvaluacionesPorCuestionario(
            @Param("cuestionarioId") Long cuestionarioId
    );
}
package mx.utvt.evaluaciondocente.repository;

import mx.utvt.evaluaciondocente.entity.Docente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocenteRepository extends JpaRepository<Docente, Long> {

    // Buscar por correo (para validar duplicados)
    Optional<Docente> findByCorreo(String correo);

    // Buscar por número de empleado (para validar duplicados)
    Optional<Docente> findByNumeroEmpleado(String numeroEmpleado);

    // Verificar si existe un correo
    boolean existsByCorreo(String correo);

    // Verificar si existe un número de empleado
    boolean existsByNumeroEmpleado(String numeroEmpleado);

    // Buscar docentes por materia
    List<Docente> findByMateriaContainingIgnoreCase(String materia);

    // Buscar por nombre o apellido
    List<Docente> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
            String nombre, String apellido
    );

    // Obtener el promedio de puntaje de un docente en todas sus evaluaciones
    @Query("""
            SELECT AVG(ev.puntajeFinal) FROM Evaluacion ev
            WHERE ev.docente.id = :docenteId
            AND ev.estado = 'COMPLETADA'
            """)
    Double obtenerPromedioEvaluacionDocente(@Param("docenteId") Long docenteId);

    // Obtener docentes ordenados por promedio de evaluación descendente
    @Query("""
            SELECT d FROM Docente d
            JOIN d.evaluaciones ev
            WHERE ev.estado = 'COMPLETADA'
            GROUP BY d
            ORDER BY AVG(ev.puntajeFinal) DESC
            """)
    List<Docente> findDocentesOrdenadosPorPromedio();
}
package mx.utvt.evaluaciondocente.repository;

import mx.utvt.evaluaciondocente.entity.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    // Buscar por correo (para validar duplicados)
    Optional<Estudiante> findByCorreo(String correo);

    // Buscar por matrícula (para validar duplicados)
    Optional<Estudiante> findByMatricula(String matricula);

    // Verificar si existe un correo (sin traer el objeto completo)
    boolean existsByCorreo(String correo);

    // Verificar si existe una matrícula
    boolean existsByMatricula(String matricula);

    // Buscar todos los estudiantes de un grupo
    List<Estudiante> findByGrupo(String grupo);

    // Buscar por nombre o apellido (búsqueda parcial, ignorando mayúsculas)
    List<Estudiante> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
            String nombre, String apellido
    );

    // Obtener estudiantes que ya evaluaron a un docente específico
    @Query("""
            SELECT e FROM Estudiante e
            JOIN e.evaluaciones ev
            WHERE ev.docente.id = :docenteId
            """)
    List<Estudiante> findEstudiantesQueEvaluaronDocente(@Param("docenteId") Long docenteId);
}
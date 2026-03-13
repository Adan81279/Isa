package mx.utvt.evaluaciondocente.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mx.utvt.evaluaciondocente.enums.EstadoEvaluacion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "evaluaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Puntaje final calculado al completar la evaluación
    @Column(name = "puntaje_final")
    private Double puntajeFinal;

    // Puntaje máximo posible (suma de puntajes máximos de preguntas)
    @Column(name = "puntaje_maximo")
    private Double puntajeMaximo;

    // Comentario general del estudiante sobre el docente
    @Column(name = "comentario_general", columnDefinition = "TEXT")
    private String comentarioGeneral;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEvaluacion estado = EstadoEvaluacion.PENDIENTE;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_completado")
    private LocalDateTime fechaCompletado;

    // Estudiante que realiza la evaluación (Evaluador)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    // Docente que es evaluado (Evaluado)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id", nullable = false)
    private Docente docente;

    // Cuestionario utilizado para la evaluación
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuestionario_id", nullable = false)
    private Cuestionario cuestionario;

    // Respuestas individuales de cada pregunta
    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RespuestaEvaluacion> respuestas = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        this.estado = EstadoEvaluacion.PENDIENTE;
    }
}
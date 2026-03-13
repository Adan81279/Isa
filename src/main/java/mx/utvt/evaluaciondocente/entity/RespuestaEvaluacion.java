package mx.utvt.evaluaciondocente.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "respuestas_evaluacion")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RespuestaEvaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Texto de la opción elegida o valor numérico en escala
    @NotNull(message = "La respuesta no puede ser nula")
    @Column(name = "valor_respuesta", nullable = false)
    private String valorRespuesta;

    // Puntaje obtenido en esta pregunta específica
    @Column(name = "puntaje_obtenido", nullable = false)
    private Integer puntajeObtenido;

    // Pregunta a la que pertenece esta respuesta
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pregunta_id", nullable = false)
    private Pregunta pregunta;

    // Evaluación a la que pertenece esta respuesta
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluacion_id", nullable = false)
    private Evaluacion evaluacion;
}

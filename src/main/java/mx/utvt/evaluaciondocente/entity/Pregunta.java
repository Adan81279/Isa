package mx.utvt.evaluaciondocente.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mx.utv.evaluaciondocente.enums.TipoPregunta;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "preguntas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El texto de la pregunta no puede estar vacío")
    @Column(name = "texto_pregunta", nullable = false, columnDefinition = "TEXT")
    private String textoPregunta;

    @NotNull(message = "El tipo de pregunta es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pregunta", nullable = false)
    private TipoPregunta tipoPregunta;

    // Opciones separadas por coma para OPCION_MULTIPLE
    // Ej: "Nunca,A veces,Frecuentemente,Siempre"
    @Column(name = "opciones_respuesta", columnDefinition = "TEXT")
    private String opcionesRespuesta;

    // Puntaje máximo que vale esta pregunta
    @Column(name = "puntaje_maximo", nullable = false)
    private Integer puntajeMaximo = 5;

    // Orden de aparición en el cuestionario
    @Column(nullable = false)
    private Integer orden = 1;

    // Relación con el cuestionario al que pertenece
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuestionario_id", nullable = false)
    private Cuestionario cuestionario;

    // Respuestas dadas a esta pregunta en distintas evaluaciones
    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RespuestaEvaluacion> respuestas = new ArrayList<>();
}
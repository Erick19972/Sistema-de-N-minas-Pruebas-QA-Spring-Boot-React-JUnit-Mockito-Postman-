package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@Table(name = "tipo_evaluacion")
@AllArgsConstructor
@NoArgsConstructor
public class EvaluacionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_evaluacion")
    private String nombreEvaluacion;

    @Column(name = "nivel_educativo_evaluacion")
    private String nivelEducativoEvaluacion;
}

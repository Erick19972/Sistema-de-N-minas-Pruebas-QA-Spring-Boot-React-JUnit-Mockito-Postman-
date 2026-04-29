package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "periodo")
public class PeriodosEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "periodo", nullable = false, length = 50)
    private String periodo;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "fecha_cambio")
    private LocalDate fechaCambio;

    @Column(name = "usuario_cambio", length = 100)
    private String usuarioCambio;

    @Column(name = "is_actual", nullable = false)
    private Boolean isActual = false;
}

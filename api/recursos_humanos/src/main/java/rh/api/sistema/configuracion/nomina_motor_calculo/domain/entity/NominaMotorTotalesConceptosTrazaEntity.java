package rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.ForeignKey;
import lombok.Data;

@Data
@Entity
@Table(name = "nomina_motor_totales_conceptos_traza")
public class NominaMotorTotalesConceptosTrazaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "totales_concepto_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_nomina_motor_totales_conceptos_traza")
    )
    @OnDelete(action = OnDeleteAction.CASCADE)
    private NominaMotorTotalesConceptosEntity concepto;

    @Column(name = "trace_log", columnDefinition = "TEXT")
    private String traceLog;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();
}

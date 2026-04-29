package rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.JobStatus;

@Entity
@Table(name = "nomina_motor_subjob_status")
@Data
public class NominaMotorSubJobStatusEntity {
    @Id
    @Column(length = 50)
    private String subJobId;

    @Column(length = 36, nullable = false)
    private String jobId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobStatus status;

    @Column(length = 500)
    private String message;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
}

package rh.core.persistence.model;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorJobStatusEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesEntity;
import rh.api.sistema.configuracion.nomina_motor_cheques.ChequeStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Setter
@Getter
@Entity
@Table(name = "nomina_motor_cheques")
public class NominaMotorChequeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_cheque", nullable = false, unique = true)
    private String numeroCheque;

    @Column(nullable = false)
    private BigDecimal monto;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChequeStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_status_id", nullable = false)
    private NominaMotorJobStatusEntity jobStatus;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cheque_reasignado_id")
    private NominaMotorChequeEntity chequeReasignado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_registra_id", nullable = false)
    private UsuarioRegistrado usuarioRegistra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_cancela_id")
    private UsuarioRegistrado usuarioCancela;

    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_empleado_id")
    private NominaMotorTotalesEntity jobEmpleado;

}
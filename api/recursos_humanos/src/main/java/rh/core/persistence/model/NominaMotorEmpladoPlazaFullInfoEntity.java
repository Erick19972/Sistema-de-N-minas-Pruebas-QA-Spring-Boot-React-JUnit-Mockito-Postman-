package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Setter
@Getter
@ToString
@Entity
@Table(name = "nomina_motor_empleado_plazas")
public class NominaMotorEmpladoPlazaFullInfoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "empleado_id", referencedColumnName = "id_numero_empleado")
    private EmpleadoEntity empleado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plaza_id", referencedColumnName = "id")
    private NominaMotorPlazaEntity plaza;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "centro_trabajo_id", referencedColumnName = "id")
    private MotorNominaCentroTrabajoEntity centroTrabajo;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_inicio")
    private Date fechaInicio;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_fin")
    private Date fechaFin;

    @Column(name = "periodo_inicio")
    private Integer periodoInicio;

    @Column(name = "periodo_fin")
    private Integer periodoFin;
}

package rh.core.persistence.model;

import java.util.Date;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "nomina_motor_empleado_plazas")
public class NominaMotorEmpladoPlazaEntity {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "empleado_id")
    private Integer empleadoId;

    @Column(name = "plaza_id")
    private Long plazaId;

    @Column(name = "centro_trabajo_id")
    private Long centroTrabajoId;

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

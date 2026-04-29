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
@Table(name = "nomina_motor_empleado_capital_humano_plazas")
public class NominaMotorEmpleadoCapitalHumanoPlazaEntity {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "empleado_id")
    private Integer empleadoId;

    @Column(name = "capital_humano_id")
    private Long capitalHumanoId;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_inicio")
    private Date fechaInicio;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_fin")
    private Date fechaFin;
    
}

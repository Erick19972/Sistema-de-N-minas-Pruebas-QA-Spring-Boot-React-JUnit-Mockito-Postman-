package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import rh.core.persistence.model.MotorNominaPercepcionEntity;
// import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorPercepcionEntity;

@Entity
@Table(name="nomina_motor_empleado_por_oficio")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NominaMotorEmpleadoOficio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column
    private Integer desde;
    @Column
    private Integer hasta;
    @Column
    private Double monto;
    @Column
    private String oficio;

    @ManyToOne
    @JoinColumn(name = "empleado_id", referencedColumnName = "id_numero_empleado")
    private EmpleadoEntity empleadoId;

    @ManyToOne
    @JoinColumn(name = "percepcion_id", referencedColumnName = "id")
    private MotorNominaPercepcionEntity percepcion_id;

    @Column
    private Integer tipo_calculo;
    @Column
    private String num_oficio;

}
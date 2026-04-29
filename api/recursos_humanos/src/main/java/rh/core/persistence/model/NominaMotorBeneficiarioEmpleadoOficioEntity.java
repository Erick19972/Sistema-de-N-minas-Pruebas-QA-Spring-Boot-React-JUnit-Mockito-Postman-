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
@Table(name = "nomina_motor_beneficiario_empleado_por_oficio")
public class NominaMotorBeneficiarioEmpleadoOficioEntity {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "beneficiario_id")
    private Long beneficiarioId;

    @Column(name = "empleado_por_oficio_id")
    private Long empleadoPorOficioId;

    
}

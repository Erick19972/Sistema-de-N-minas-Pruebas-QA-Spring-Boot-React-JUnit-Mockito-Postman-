package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;


@Data
@Entity
@Table(name="nomina_motor_calculo_extra_beneficiario")
public class NominaMotorCalculoExtraBeneficiarioEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id; 

    @Column(name = "activo")
    private Boolean activo;

    @Column(name = "tipo_calculo")
    private Integer tipoCalculo;

    @Column(name = "monto")
    private Double monto;
    
    @Column(name = "tipo_calculo_extra")
    private Integer tipoCalculoExtra;

    @Column(name = "beneficiario_id")
    private Long beneficiarioId;

}

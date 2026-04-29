package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "nomina_motor_config_isr")
public class NominaMotorConfigISREntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "cuota_fija")
    private BigDecimal cuotaFija;

    @Column(name = "limite_inferior")
    private BigDecimal limiteInferior;

    @Column(name = "limite_superior")
    private BigDecimal limiteSuperior;

    @Column(name = "porcentaje")
    private BigDecimal porcentaje;

    @Column(name = "tipo_tabla_isr")
    private Integer tipoTablaIsr;

    @Column(name = "anio_fiscal")
    private Integer anioFiscal;
}

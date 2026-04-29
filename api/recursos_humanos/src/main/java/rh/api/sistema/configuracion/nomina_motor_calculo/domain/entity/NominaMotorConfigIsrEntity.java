package rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoTablaIsr;

@Data
@Entity
@Table(name = "nomina_motor_config_isr")
public class NominaMotorConfigIsrEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "anio_fiscal",nullable = false)
    private Integer anioFiscal;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "tipo_tabla_isr",nullable = false)
    private TipoTablaIsr tipoTablaIsr;

    @Column(name = "limite_inferior", nullable = false, precision = 15, scale = 4)
    private BigDecimal limiteInferior;

    @Column(name = "limite_superior", precision = 15, scale = 4)
    private BigDecimal limiteSuperior;

    @Column(nullable = false, precision = 6, scale = 4)
    private BigDecimal porcentaje;

    @Column(name = "cuota_fija", nullable = false, precision = 15, scale = 4)
    private BigDecimal cuotaFija;
}

package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoTablaIsr;

@Data
public class NominaMotorConfigIsrDTO implements Serializable{
    private Long id;
    private Integer anioFiscal;
    private TipoTablaIsr tipoTablaIsr;
    private BigDecimal limiteInferior;
    private BigDecimal limiteSuperior;
    private BigDecimal porcentaje;
    private BigDecimal cuotaFija;
}

package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;

@Data
@AllArgsConstructor
public class TotalesAgrupadosDTO {
    private String claveEstatal;
    private TipoConcepto tipoConcepto;
    private BigDecimal montoTotal;


}

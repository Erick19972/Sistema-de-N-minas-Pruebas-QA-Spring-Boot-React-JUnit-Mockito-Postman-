package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;

@Data
public class NominaMotorTotalesConceptosDTO {
    private Long id;
    private TipoConcepto tipoConcepto;
    private String claveEstatal;
    @JsonIgnore
    private String claveFederal;
    private String descripcion;
    private BigDecimal monto;
    private Integer desde;
    private Integer hasta;
    private Boolean visibleRecibo;
    private NominaStatus status;
    private Integer periodoAplicacion;
}

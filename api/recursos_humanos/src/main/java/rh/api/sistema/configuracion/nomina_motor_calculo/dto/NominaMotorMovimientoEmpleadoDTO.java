package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NominaMotorMovimientoEmpleadoDTO  implements Serializable{
    private Long id;
    private Long idEmpleado;
    private Long idConcepto;
    private BigDecimal monto;
    private String observaciones;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}

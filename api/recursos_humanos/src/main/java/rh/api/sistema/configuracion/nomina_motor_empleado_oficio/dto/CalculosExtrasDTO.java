package rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto;

import lombok.Data;

@Data

public class CalculosExtrasDTO {

    private Integer id;
    private Boolean activo;
    private Integer tipo_calculo;
    private Double monto;

}
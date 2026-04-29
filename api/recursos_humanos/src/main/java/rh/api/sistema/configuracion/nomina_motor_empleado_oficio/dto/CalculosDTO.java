package rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto;

import lombok.Data;

@Data

public class CalculosDTO {
    private CalculosExtrasDTO aguinaldo;
    private CalculosExtrasDTO vacaciones;
    private CalculosExtrasDTO bonos;
    private CalculosExtrasDTO incapacidades;
    private CalculosExtrasDTO pagos_extras;
}
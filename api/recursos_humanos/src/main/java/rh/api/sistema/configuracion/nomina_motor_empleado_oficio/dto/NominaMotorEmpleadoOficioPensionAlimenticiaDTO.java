package rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto;

import lombok.Data;

import java.util.List;

@Data
public class NominaMotorEmpleadoOficioPensionAlimenticiaDTO {

    private Integer desde;
    private Integer hasta;
    private Double monto;
    private String oficio;
    private String empleadoId;
    private String percepcion_id;
    private Integer tipo_calculo;
    private String num_oficio;
    private PensionAlimenticiaBeneficiarioDTO beneficiario;

}

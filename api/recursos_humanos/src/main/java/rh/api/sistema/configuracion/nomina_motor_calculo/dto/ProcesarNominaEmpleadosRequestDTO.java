package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.util.List;
import lombok.Data;

@Data
public class ProcesarNominaEmpleadosRequestDTO {

    private List<EmpleadoNominaDTO> empleados;
}

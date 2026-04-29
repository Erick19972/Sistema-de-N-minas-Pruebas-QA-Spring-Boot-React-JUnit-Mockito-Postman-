package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoNomina;

@Getter
@Setter
@AllArgsConstructor
public class NominaJobDTO {
    private String jobId;
    private List<EmpleadoNominaDTO> empleados;
    private String subJobId;
    private Integer  numeroQuincena;
    private TipoNomina tipoNomina;
    private boolean reprocesamiento;
    private NominaMotorTipoTabuladorDTO tabulador;

}

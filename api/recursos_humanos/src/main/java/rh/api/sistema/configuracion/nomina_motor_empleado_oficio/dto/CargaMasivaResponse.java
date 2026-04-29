package rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto;

import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class CargaMasivaResponse {
    private int totalInsertados;
    private int totalOmitidos;
    private List<NominaMotorEmpleadoOficioDTO> registrosOmitidos; 

    private List<NominaMotorEmpleadoOficioDTO> registrosExcluidosPorCodigo;
    private List<NominaMotorEmpleadoOficioDTO> registrosDuplicados;
    private List<NominaMotorEmpleadoOficioDTO> omitidosPorEmpleado;
    private List<NominaMotorEmpleadoOficioDTO> omitidosPorPercepcion;
    private List<NominaMotorEmpleadoOficioDTO> omitidosPorAmbos;
    
    private Map<String, Integer> conteoOmitidosPorEmpleado;
    private Map<String, Integer> conteoOmitidosPorPercepcion;

    }
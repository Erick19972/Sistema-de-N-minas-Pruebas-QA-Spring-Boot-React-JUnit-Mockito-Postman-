package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.time.LocalDateTime;

import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.BusinessJobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.JobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TimbradoStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoNomina;

@Data
public class NominaMotorJobStatusDTO {
    private String jobId;

    private JobStatus status;

    private String message;

    private LocalDateTime startTime;
    
    private LocalDateTime endTime;

    private Integer numeroQuincena;

    private TipoNomina tipoNomina;

    private String descripcion;

    private Integer totalBatches;

    private BusinessJobStatus businessJobStatus;

    private TimbradoStatus timbradoStatus;

    private Integer totalRegistros;

    private Integer totalOk;

    private Integer totalErrores;

    private Boolean afectacionContable;

    private LocalDateTime fechaRegistro;

    private LocalDateTime fechaActualizacion;

    private Long tabuladorNombreId;

    private String tabuladorDescripcion;

    private Long tipoNominaId;

    private String tipoNominaDescripcion;

}

package rh.api.sistema.configuracion.nomina_motor_cheques.dto;

import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.BusinessJobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.JobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TimbradoStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorJobStatusEntity;

import java.time.LocalDateTime;

@Data
public class JobStatusResponseDTO {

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

    public JobStatusResponseDTO(NominaMotorJobStatusEntity jobStatus) {
        this.jobId = jobStatus.getJobId();
        this.status = jobStatus.getStatus();
        this.message = jobStatus.getMessage();
        this.startTime = jobStatus.getStartTime();
        this.endTime = jobStatus.getEndTime();
        this.numeroQuincena = jobStatus.getNumeroQuincena();
        this.tipoNomina = jobStatus.getTipoNomina();
        this.descripcion = jobStatus.getDescripcion();
        this.totalBatches = jobStatus.getTotalBatches();
        this.businessJobStatus = jobStatus.getBusinessJobStatus();
        this.timbradoStatus = jobStatus.getTimbradoStatus();
        this.totalRegistros = jobStatus.getTotalRegistros();
        this.totalOk = jobStatus.getTotalOk();
        this.totalErrores = jobStatus.getTotalErrores();
        this.afectacionContable = jobStatus.getAfectacionContable();
        this.fechaRegistro = jobStatus.getFechaRegistro();
        this.fechaActualizacion = jobStatus.getFechaActualizacion();
    }
}
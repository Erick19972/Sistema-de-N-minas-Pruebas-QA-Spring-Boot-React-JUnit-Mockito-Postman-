package rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.BusinessJobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.JobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TimbradoStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoNomina;

@Entity
@Table(name = "nomina_motor_job_status")
@Data
public class NominaMotorJobStatusEntity {
    @Id
    @Column(length = 36)
    private String jobId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobStatus status;

    @Column(length = 500)
    private String message;

    @Column(name = "fecha_hora_inicio")
    private LocalDateTime startTime;

    @Column(name = "fecha_hora_fin")
    private LocalDateTime endTime;

    @Column(name = "numero_quincena")
    private Integer numeroQuincena;

    @Column(length = 50,name = "tipo_nomina")
    @Enumerated(EnumType.STRING)
    private TipoNomina tipoNomina;

    @Column(length = 255,name = "descripcion")
    private String descripcion;

    @Column(name = "total_batches")
    private Integer totalBatches;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, name = "business_job_status")
    private BusinessJobStatus businessJobStatus;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, name = "timbrado_status")
    private TimbradoStatus timbradoStatus;

    @Column(name = "total_registros")
    private Integer totalRegistros;

    @Column(name = "total_ok")
    private Integer totalOk;

    @Column(name = "total_errores")
    private Integer totalErrores;

    @Column(name = "afectacion_contable")
    private Boolean afectacionContable;

    @Column(name = "fecha_registro", updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_actualizacion")
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;

    @Column(name = "tabulador_nombre_id")
    private Long tabuladorNombreId;

    @Column(length = 512,name = "tabulador_descripcion")
    private String tabuladorDescripcion;

    @Column(name = "tipo_nomina_id")
    private Long tipoNominaId;

    @Column(length = 512,name = "tipo_nomina_descripcion")
    private String tipoNominaDescripcion;


    public NominaMotorJobStatusEntity() {}

    public NominaMotorJobStatusEntity(String jobId, JobStatus status, String message,Integer numeroQuincena,
    TipoNomina tipoNomina,
    String descripcion,
    Integer totalBatches,
    Long tabuladorNombreId,
    String tabuladorDescripcion,
    Long tipoNominaId,
    String tipoNominaDescripcion) {
        this.jobId = jobId;
        this.status = status;
        this.message = message;
        this.numeroQuincena = numeroQuincena;
        this.tipoNomina = tipoNomina;
        this.descripcion = descripcion;
        this.totalBatches = totalBatches;
        this.totalRegistros = NominaConstants.ZERO;
        this.totalOk = NominaConstants.ZERO;
        this.totalErrores = NominaConstants.ZERO;
        this.afectacionContable = false;
        this.tabuladorNombreId = tabuladorNombreId;
        this.tabuladorDescripcion = tabuladorDescripcion;
        this.tipoNominaId = tipoNominaId;
        this.tipoNominaDescripcion = tipoNominaDescripcion;
    }


}

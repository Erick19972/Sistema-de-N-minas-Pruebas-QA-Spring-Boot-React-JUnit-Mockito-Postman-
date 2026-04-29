package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.BusinessJobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.JobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TimbradoStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorJobStatusEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorSubJobStatusEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorJobStatusDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTipoTabuladorDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.NominaMotorJobStatusMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorJobStatusRepository;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorSubJobStatusRepository;

@Service
@RequiredArgsConstructor
public class NominaMotorJobStatusService {

    private final NominaMotorJobStatusRepository jobStatusRepository;

    private final NominaMotorSubJobStatusRepository subJobStatusRepository;

    private final NominaMotorJobStatusMapper jobStatusMapper;

    @Transactional
    public NominaMotorJobStatusDTO createJob(String jobId, Integer numeroQuincena, TipoNomina tipoNomina,
            String descripcion, int totalBatches,NominaMotorTipoTabuladorDTO tabulador) {
        NominaMotorJobStatusEntity entity = new NominaMotorJobStatusEntity(
                jobId, JobStatus.PENDING, NominaConstants.VACIO, numeroQuincena, tipoNomina, descripcion, totalBatches,
                tabulador.getId(),tabulador.getDescripcion(),
                0L,""
                );
        entity = jobStatusRepository.save(entity);
        return jobStatusMapper.toDto(entity);
    }


    @Transactional
    public NominaMotorJobStatusDTO reprocesarJob(NominaMotorJobStatusDTO job,int totalBatches) {
        
        NominaMotorJobStatusEntity entity = jobStatusRepository.findById(job.getJobId())
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró la nómina con JobId: " + job.getJobId()));

        entity.setEndTime(null);
        entity.setStartTime(null);
        entity.setStatus(JobStatus.PENDING);
        entity.setMessage(NominaConstants.VACIO);
        entity.setTotalBatches(totalBatches);
        entity.setTotalRegistros(NominaConstants.ZERO);
        entity.setTotalOk(NominaConstants.ZERO);
        entity.setTotalErrores(NominaConstants.ZERO);

        entity = jobStatusRepository.save(entity);
        return jobStatusMapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public NominaMotorJobStatusDTO getJobStatus(String jobId) {
        NominaMotorJobStatusEntity entity = jobStatusRepository.findById(jobId).orElse(null);
        return jobStatusMapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public Page<NominaMotorJobStatusDTO> getAllJobStatuses(Pageable pageable) {
        Page<NominaMotorJobStatusEntity> page = jobStatusRepository.findAll(pageable);
        return page.map(jobStatusMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<NominaMotorJobStatusDTO> getAllJobByStatus(Pageable pageable, String bussinessStatus) {
        BusinessJobStatus.valueOf(bussinessStatus);
        Page<NominaMotorJobStatusEntity> page = jobStatusRepository.findByBusinessJobStatus(pageable,BusinessJobStatus.from(bussinessStatus));
        return page.map(jobStatusMapper::toDto);
    }

    @Transactional
    public void createSubJob(String subJobId, String jobId) {
        NominaMotorSubJobStatusEntity subJob = new NominaMotorSubJobStatusEntity();
        subJob.setSubJobId(subJobId);
        subJob.setJobId(jobId);
        subJob.setStatus(JobStatus.PENDING);
        subJob.setMessage(NominaConstants.PENDIENTE);
        subJobStatusRepository.save(subJob);
    }

    @Transactional
    public void updateSubJobStatus(String subJobId, JobStatus status, String message) {
        NominaMotorSubJobStatusEntity subJob = subJobStatusRepository.findById(subJobId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el subJob " + subJobId));
        subJob.setStatus(status);
        subJob.setMessage(message);
        if (status == JobStatus.PROCESSING && subJob.getStartTime() == null) {
            subJob.setStartTime(LocalDateTime.now());
        }
        if (status == JobStatus.COMPLETED || status == JobStatus.ERROR) {
            subJob.setEndTime(LocalDateTime.now());
        }
        subJobStatusRepository.save(subJob);
    }

    @Transactional
    public void refreshMainJobStatus(String jobId) {
        List<NominaMotorSubJobStatusEntity> subJobs = subJobStatusRepository.findByJobId(jobId);
        if (subJobs.isEmpty())
            return;

        long completed = subJobs.stream().filter(j -> j.getStatus() == JobStatus.COMPLETED).count();
        long error = subJobs.stream().filter(j -> j.getStatus() == JobStatus.ERROR).count();
        long processing = subJobs.stream().filter(j -> j.getStatus() == JobStatus.PROCESSING).count();
        long pending = subJobs.stream().filter(j -> j.getStatus() == JobStatus.PENDING).count();

        NominaMotorJobStatusEntity job = jobStatusRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el job " + jobId));

        if (completed == subJobs.size()) {
            job.setStatus(JobStatus.COMPLETED);
            job.setBusinessJobStatus(BusinessJobStatus.PRE_NOMINA);
            job.setMessage("Todos los sublotes completados");
            if (job.getEndTime() == null)
                job.setEndTime(LocalDateTime.now());
        } else if (error > 0) {
            job.setStatus(JobStatus.ERROR);
            job.setMessage("Al menos un sublote falló");
            if (job.getEndTime() == null)
                job.setEndTime(LocalDateTime.now());
        } else if (processing > 0) {
            job.setStatus(JobStatus.PROCESSING);
            job.setMessage("Procesando sublotes...");
            if (job.getStartTime() == null)
                job.setStartTime(LocalDateTime.now());
        } else if (pending == subJobs.size()) {
            job.setStatus(JobStatus.PENDING);
            job.setMessage("Pendiente de procesamiento");
        }
        jobStatusRepository.save(job);
    }

    @Transactional
    public void eliminarSubJobsPorJobId(String jobId) {
        subJobStatusRepository.deleteByJobId(jobId);
    }

    @Transactional
    public NominaMotorJobStatusEntity updateBusinessStatus(String jobId, BusinessJobStatus status) {
        return updateOrThrow(jobId, e -> e.setBusinessJobStatus(status));
    }

    @Transactional
    public NominaMotorJobStatusEntity updateTimbradoStatus(String jobId, TimbradoStatus status) {
        return updateOrThrow(jobId, e -> e.setTimbradoStatus(status));
    }

    @Transactional
    public NominaMotorJobStatusEntity updateAfectacionContable(String jobId, Boolean afectacion) {
        return updateOrThrow(jobId, e -> e.setAfectacionContable(afectacion));
    }

    /**
     * Helper genérico para actualizar un campo existente.
     * Si el jobId no existe, lanza excepción.
     */
    private NominaMotorJobStatusEntity updateOrThrow(String jobId, Consumer<NominaMotorJobStatusEntity> mutator) {
        var entity = jobStatusRepository.findById(jobId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No se encontro jobId=" + jobId));

        mutator.accept(entity);
        return jobStatusRepository.save(entity);
    }
}

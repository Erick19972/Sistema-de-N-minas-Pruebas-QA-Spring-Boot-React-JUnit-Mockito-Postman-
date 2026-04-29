package rh.api.sistema.configuracion.centros_trabajo;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.centros_trabajo.dtos.CentroTrabajoAsyncProcessor;
import rh.api.sistema.configuracion.centros_trabajo.dtos.ResultadoCargaCentrosDTO;
import rh.core.exception.ApiException;
import rh.core.persistence.model.CentrosTrabajoCargaJobEntity;
import rh.core.persistence.model.MotorNominaCentroTrabajoEntity;
import rh.core.persistence.model.TipoCentroTrabajoEntity;
import rh.core.persistence.repository.CentrosTrabajoCargaJobRepository;
import rh.core.persistence.repository.MotorNominaCentroTrabajoRepository;
import rh.core.persistence.repository.TipoCentroTrabajoRepository;

@Service
@Slf4j
public class CentroTrabajoService {

    @Autowired
    private TipoCentroTrabajoRepository tipoCentroTrabajoRepository;

    @Autowired
    private CentrosTrabajoCargaJobRepository jobRepo;

    @Autowired
    private CentroTrabajoAsyncProcessor asyncProcessor;

    @Autowired
    private MotorNominaCentroTrabajoRepository cctRepository;

    public TipoCentroTrabajoEntity obtenerTipoCentroTrabajoPorId(final Integer idTipoCentroTrabajo) throws Exception {
        if (idTipoCentroTrabajo == null) {
            throw new IllegalArgumentException("El ID del tipo centro de trabajo no puede ser null.");
        }

        try {
            Optional<TipoCentroTrabajoEntity> resultTC = tipoCentroTrabajoRepository.findById(idTipoCentroTrabajo);

            return resultTC.orElseThrow(() -> {
                log.error("No se encontraron datos para el ID: {}", idTipoCentroTrabajo);
                return new ApiException(String.valueOf(HttpStatus.NOT_FOUND), "No se encontraron datos para el ID: " + idTipoCentroTrabajo);
            });

        } catch (DataAccessException e) {
            log.error("Error al acceder a la base de datos: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error al acceder a la base de datos.", e);
        } catch (Exception e) {
            log.error("Ocurrió un error inesperado: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado.", e);
        }
    }

    public List<TipoCentroTrabajoEntity> obtenerTipoCentrosTrabajo() throws Exception {
        try {
            return tipoCentroTrabajoRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener centros de trabajo: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrió un error al obtener la lista de tipos centros de trabajo.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el método obtenerTipoCentrosTrabajo: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al obtener la lista de tipos centros de trabajo.", e);
        }
    }

    public TipoCentroTrabajoEntity guardarTipoCentroTrabajo(final TipoCentroTrabajoEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            TipoCentroTrabajoEntity tipoCt = tipoCentroTrabajoRepository.findById(
                            request.getIdTipoCentroTrabajo() != null ? Math.toIntExact(request.getIdTipoCentroTrabajo()) : 0)
                    .orElse(new TipoCentroTrabajoEntity());

            actualizarDatosTipoCentroTrabajo(tipoCt, request);

            // Guardar y devolver la entidad actualizada
            return tipoCentroTrabajoRepository.saveAndFlush(tipoCt);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar centro de trabajo: {}", e.getMessage(), e);
            throw new Exception("Ocurrió un error inesperado al guardar o actualizar el centro de trabajo.", e);
        }
    }

    private void actualizarDatosTipoCentroTrabajo(TipoCentroTrabajoEntity tipoCT, TipoCentroTrabajoEntity request) {
        tipoCT.setNivelEducativo(request.getNivelEducativo());
        tipoCT.setModalidad(request.getModalidad());
        tipoCT.setAlumnosXGrupo(request.getAlumnosXGrupo());
    }

    public boolean eliminarTipoCentroTrabajoPorId(final Integer id) {
        return tipoCentroTrabajoRepository.findById(id)
                .map(tipoCentroTrabajo -> {
                    tipoCentroTrabajoRepository.delete(tipoCentroTrabajo);
                    log.info("Tipo Centro de Trabajo con ID: " + id + " eliminado exitosamente.");
                    return true;
                })
                .orElseGet(() -> {
                    log.info("No se encontró Centro de Trabajo con el ID: " + id);
                    return false;
                });
    }

    public List<MotorNominaCentroTrabajoEntity> obtenerListaCentroTrabajo(){
        return cctRepository.findAll();
    }

    public List<MotorNominaCentroTrabajoEntity> obtenerListaCentroTrabajoByClaveCct(String claveCct){
        return cctRepository.findByClaveCctContains(claveCct);
    }


    public String startCarga(MultipartFile file, boolean actualizarSiExiste, Integer tipoCctDefault) throws Exception {
        if (tipoCctDefault == null || tipoCctDefault <= 0 || !tipoCentroTrabajoRepository.existsById(tipoCctDefault)) {
            throw new IllegalArgumentException("tipoCctDefault es requerido y debe existir en tipo_centro_trabajo");
        }

        String jobId = UUID.randomUUID().toString();

        // Persistir Job en estado PENDING
        CentrosTrabajoCargaJobEntity job = CentrosTrabajoCargaJobEntity.builder()
                .id(jobId)
                .archivo(file != null ? file.getOriginalFilename() : null)
                .estado("PENDING")
                .mensaje("En cola")
                .inicio(Instant.now())
                .build();
        jobRepo.save(job);

        // Guardar archivo en /opt/SIAPSEZ/tmp o fallback a java.io.tmpdir
        File targetFile;
        try {
            File tmpDir = new File("/opt/SIAPSEZ/tmp");
            if (!tmpDir.exists() && !tmpDir.mkdirs()) {
                throw new IllegalStateException("No se pudo crear /opt/SIAPSEZ/tmp");
            }
            if (!tmpDir.canWrite()) {
                throw new IllegalStateException("Sin permisos de escritura en /opt/SIAPSEZ/tmp");
            }
            targetFile = new File(tmpDir, "centros_" + jobId + ".xlsx");
            try (InputStream is = file.getInputStream(); FileOutputStream fos = new FileOutputStream(targetFile)) {
                is.transferTo(fos);
            }
        } catch (Exception ioEx) {
            log.warn("Fallo al usar /opt/SIAPSEZ/tmp, fallback a java.io.tmpdir. Causa: {}", ioEx.getMessage());
            String sysTmp = System.getProperty("java.io.tmpdir");
            File fallbackDir = new File(sysTmp);
            if (!fallbackDir.exists() && !fallbackDir.mkdirs()) {
                throw new IllegalStateException("No se pudo usar tampoco java.io.tmpdir=" + sysTmp);
            }
            targetFile = new File(fallbackDir, "centros_" + jobId + ".xlsx");
            try (InputStream is = file.getInputStream(); FileOutputStream fos = new FileOutputStream(targetFile)) {
                is.transferTo(fos);
            }
            CentrosTrabajoCargaJobEntity j = jobRepo.findById(jobId).orElse(job);
            j.setMensaje("Guardado en carpeta temporal del sistema: " + targetFile.getAbsolutePath());
            jobRepo.save(j);
        }

        // Disparar procesamiento asíncrono (el processor NO depende del service)
        asyncProcessor.processAsync(jobId, targetFile.getAbsolutePath(), actualizarSiExiste, tipoCctDefault);

        return jobId;
    }
}

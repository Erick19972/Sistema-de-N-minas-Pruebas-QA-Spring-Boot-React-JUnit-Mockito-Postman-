package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import java.util.List;
import java.util.concurrent.BlockingQueue;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.JobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.EmpleadoNominaDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaJobDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorJobStatusDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTipoTabuladorDTO;

@Service
@RequiredArgsConstructor
@Slf4j
public class NominaReprocesarService {
    private final BlockingQueue<NominaJobDTO> nominaQueue;

    private final NominaMotorJobStatusService jobStatusService;

    private final NominaMotorJobEmpleadoService nominaMotorJobEmpleadoService;

    private final NominaMotorTotalesService nominaMotorTotalesService;
    @Async
    public void reprocesarNominaByJobIdAsync(NominaMotorJobStatusDTO jobStatus,NominaMotorTipoTabuladorDTO tabulador) {
        String jobId = jobStatus.getJobId();
        try {

            jobStatusService.eliminarSubJobsPorJobId(jobId);

            nominaMotorTotalesService.eliminarTotalesByJobId(jobId);

            List<EmpleadoNominaDTO> empleados = nominaMotorJobEmpleadoService.findEmpleadosByJobId(jobId);
            
            reprocesarEmpleadosInterno(jobStatus, tabulador, empleados,true);
  
        } catch (Exception ex) {
            manejarError(jobStatus, jobId, ex);
        }
    }

    @Async
    public void reprocesarEmpleadosNominaByJobIdAsync(NominaMotorJobStatusDTO jobStatus,
            NominaMotorTipoTabuladorDTO tabulador,
            List<EmpleadoNominaDTO> empleadosPeticion
            ) {
        String jobId = jobStatus.getJobId();
        try {
            
            
            List<EmpleadoNominaDTO> empleados = nominaMotorJobEmpleadoService.reprocesoEmpleados(jobId,empleadosPeticion);

            jobStatusService.eliminarSubJobsPorJobId(jobId);
            
            nominaMotorTotalesService.eliminarTotalesByListEmpleados(jobId,empleados);
           
            reprocesarEmpleadosInterno(jobStatus, tabulador, empleados, false);
        } catch (Exception ex) {
            manejarError(jobStatus, jobId, ex);
        }
    }


    public void reprocesarEmpleadosInterno(NominaMotorJobStatusDTO jobStatus,
            NominaMotorTipoTabuladorDTO tabulador,
            List<EmpleadoNominaDTO> empleados,
            boolean esReprocesoCompleto
            ) {
            String jobId = jobStatus.getJobId();
 
            if (empleados == null || empleados.isEmpty()) {
                jobStatus.setStatus(JobStatus.ERROR);
                jobStatus.setMessage("No hay empleados para reprocesar.");
                jobStatusService.refreshMainJobStatus(jobId);
                return;
            }

            int batchSize = NominaConstants.TAMANIO_SUBLOTE;

            for (int i = 0; i < empleados.size(); i += batchSize) {
                List<EmpleadoNominaDTO> subEmpleados = empleados.subList(i, Math.min(i + batchSize, empleados.size()));
                String subJobId = jobId + "-sub" + (i / batchSize + 1);

                jobStatusService.createSubJob(subJobId, jobId);

                NominaJobDTO subJob = new NominaJobDTO(jobId, subEmpleados, subJobId, jobStatus.getNumeroQuincena(),
                        jobStatus.getTipoNomina(), true,tabulador);
                try {
                    nominaQueue.put(subJob);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    jobStatusService.refreshMainJobStatus(jobId);
                    jobStatus.setStatus(JobStatus.ERROR);
                    jobStatus.setMessage("Error al encolar el sublote");
                }
            }
    }

    private void manejarError(NominaMotorJobStatusDTO jobStatus, String jobId, Exception ex) {
        jobStatus.setStatus(JobStatus.ERROR);
        jobStatus.setMessage("Error inesperado en reprocesamiento: " + ex.getMessage());
        jobStatusService.refreshMainJobStatus(jobId);
        log.error("Error inesperado en reprocesamiento de jobId {}: {}", jobId, ex.getMessage(), ex);
    }
}

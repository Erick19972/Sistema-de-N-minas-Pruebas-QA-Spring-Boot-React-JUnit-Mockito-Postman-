package rh.api.sistema.configuracion.nomina_motor_calculo.job;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;

import javax.annotation.PostConstruct;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.JobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaJobDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorJobEmpleadoService;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorJobStatusService;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaService;

@Service
@RequiredArgsConstructor
@Slf4j
public class NominaJobConsumer {

    private final BlockingQueue<NominaJobDTO> nominaQueue;
    private final NominaService nominaService;

    private final NominaMotorJobStatusService jobStatusService;
    private final NominaMotorJobEmpleadoService nominaMotorJobEmpleadoService;
    private final ExecutorService nominaExecutorService;

    @PostConstruct
    public void startConsuming() {
        Runnable consumer = () -> {
            while (true) {
                try {
                    NominaJobDTO subJob = nominaQueue.take();
                    jobStatusService.updateSubJobStatus(subJob.getSubJobId(), JobStatus.PROCESSING,"Procesando sublote...");
                    jobStatusService.refreshMainJobStatus(subJob.getJobId());

                    nominaExecutorService.submit(() -> {
                        try {
                            if(!subJob.isReprocesamiento()){
                                nominaMotorJobEmpleadoService.guardarEmpleadosPorJobId(subJob.getJobId(), subJob.getEmpleados());
                            }

                            nominaService.procesarLoteEmpleados(subJob.getEmpleados(), subJob.getJobId(), subJob.getSubJobId(),subJob.getNumeroQuincena(),subJob.getTipoNomina(),subJob.isReprocesamiento(),subJob.getTabulador());
                            jobStatusService.updateSubJobStatus(subJob.getSubJobId(), JobStatus.COMPLETED,"Sublote completado");
                        } catch (Exception e) {
                            log.error("Error al procesar Lote {}",e.getMessage(),e);
                            jobStatusService.updateSubJobStatus(subJob.getSubJobId(), JobStatus.ERROR, "Error: " + e.getMessage());
                        }
                        // Actualiza el estado del job principal (padre) según los sublotes
                        jobStatusService.refreshMainJobStatus(subJob.getJobId());
                    });
    
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        };
        new Thread(consumer).start();
    }
}

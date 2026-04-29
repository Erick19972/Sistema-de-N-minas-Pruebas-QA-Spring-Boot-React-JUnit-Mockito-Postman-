package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoEmpleadoPlaza;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.EmpleadoNominaDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTipoTabuladorDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.PlazaEmpleadoPuestoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.procesador.NominaQuincenalProcesador;

@Service
@RequiredArgsConstructor
@Slf4j
public class NominaService {

    private final NominaQuincenalProcesador nominaQuincenalProcesador;

    private final NominaConfigService nominaConfigService;



    private final NominaMotorPlazaEmpleadoService nominaMotorPlazaEmpleadoService;

    public void procesarLoteEmpleados(List<EmpleadoNominaDTO> empleados,String jobId,String subJobId,Integer quincena,TipoNomina tipoNomina,boolean reprocesamiento, NominaMotorTipoTabuladorDTO tabulador) {
        
        StopWatch stopWatchParametros = new StopWatch("Párametros Globales");

        ParametrosGlobalesNomina parametrosGlobalesNomina = nominaConfigService.getGlobalParameters(quincena,tipoNomina, stopWatchParametros);

        if (log.isDebugEnabled()) {
            log.debug("Resumen global de tiempos para párametros globales \n{}",  stopWatchParametros.prettyPrint());
        }
        
        empleados.parallelStream().forEach(empleado -> {
            try {
                calcularConceptosPorEmpleado(empleado.getIdEmpleado(),empleado.getIdPlaza(),parametrosGlobalesNomina,jobId,subJobId,reprocesamiento,tabulador);
            } catch (Exception ex) {
                log.error("Error {}",ex.getMessage(),ex);
                // Aquí puedes loguear el error, notificar, etc.
            }
        });
        
    }

    private void calcularConceptosPorEmpleado(Long idEmpleado,Long plazaId,ParametrosGlobalesNomina parametrosGlobalesNomina,
    String jobId,
    String subJobId,
    boolean reprocesamiento,
    NominaMotorTipoTabuladorDTO tabulador) {
        

        StopWatch stopWatch = new StopWatch("Proceso completo de nómina para empleadoId=" + idEmpleado);
        
        stopWatch.start("Recuperar plazas del empleado");
        List<PlazaEmpleadoPuestoDTO> plazas = nominaMotorPlazaEmpleadoService
                .getPlazaPuestoByEmpleadoIdAndPlazaId(parametrosGlobalesNomina.getQuincena(),idEmpleado,plazaId,parametrosGlobalesNomina.getPorcentajeDefaultIsssteZac());
        stopWatch.stop();

        for (PlazaEmpleadoPuestoDTO plaza : plazas) {
            procesarPlaza(idEmpleado, plaza,
                        parametrosGlobalesNomina, stopWatch, jobId,subJobId,reprocesamiento,tabulador);
        }

        if (log.isDebugEnabled()) {
            log.debug("Resumen global de tiempos para empleadoId={}\n{}", idEmpleado, stopWatch.prettyPrint());
        }

    }

    private void procesarPlaza(Long idEmpleado,
            PlazaEmpleadoPuestoDTO plaza,
            ParametrosGlobalesNomina parametros,
            StopWatch stopWatch,
            String jobId,
            String subJobId,
            boolean reprocesamiento,
            NominaMotorTipoTabuladorDTO tabulador) {
        NominaContexto ctx = new NominaContexto();
        

        ctx.setIdEmpleado(idEmpleado);
        ctx.setPlaza(plaza);
        ctx.setStopWatch(stopWatch);
        ctx.setReprocesamiento(reprocesamiento);
        ctx.setTabulador(tabulador);
        TipoEmpleadoPlaza tipo = TipoEmpleadoPlaza.DESCONOCIDO;
        if (plaza != null && plaza.getTipoEmpleadoPlaza() != null) {
            tipo = plaza.getTipoEmpleadoPlaza();
        }
        ctx.setTipoEmpleadoPlaza(tipo);
        
        nominaQuincenalProcesador.procesar(ctx, parametros,jobId,subJobId);

    }

}

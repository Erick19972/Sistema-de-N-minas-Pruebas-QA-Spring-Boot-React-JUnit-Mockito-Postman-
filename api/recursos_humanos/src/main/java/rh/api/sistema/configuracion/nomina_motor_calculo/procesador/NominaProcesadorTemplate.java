package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;



import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StopWatch;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorTotalesService;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil.PercepcionesTotal;
@RequiredArgsConstructor
public abstract class NominaProcesadorTemplate {

    private static final Logger LOGGER = LoggerFactory.getLogger(NominaProcesadorTemplate.class);

    protected final NominaValidacionService nominaValidacionService;
    protected final NominaPercepcionService percepcionService;
    protected final NominaDeduccionService deduccionService;
    protected final NominaIsrService isrService;
    protected final NominaCalcularConceptosPosterioresIsr nominaCalcularConceptosPosterioresIsr;
    protected final NominaTotalesService totalesService;
    protected final NominaMotorTotalesService nominaMotorTotalesService;
    protected final NominaDatosAuxiliaresService nominaDatosAuxiliaresService;
    protected final NominaPercepcionesPiramidadasService nominaPercepcionesPiramidadasService;
    protected final NominaConceptoNoVisibleService nominaConceptoNoVisibleService;
    protected final NominaConceptIsrPersonalizado nominaConceptIsrPersonalizado;
    public final void procesar(NominaContexto contexto, ParametrosGlobalesNomina parametros,String jobId,String subJobId) {
        LOGGER.debug("Inicio del procesamiento de nómina.");

        contexto.getResultadoNomina().setPlaza(contexto.getPlaza());
        contexto.getResultadoNomina().setJobId(jobId);
        contexto.getResultadoNomina().setSubJobId(subJobId);

        StopWatch stopWatch = contexto.getStopWatch();


        stopWatch.start("Validación del contexto");
        nominaValidacionService.validarContexto(contexto);
        stopWatch.stop();

        stopWatch.start("Carga de datos auxiliares");
        cargarDatosAuxiliares(contexto, parametros);
        stopWatch.stop();

        stopWatch.start("Cálculo de percepciones");
        percepcionService.calcular(contexto, parametros);
        stopWatch.stop();
        
        stopWatch.start("Cálculo de totales de percepciones");
        PercepcionesTotal totalPercepciones = NominaAcumuladoresUtil
                .calcularTotalesPercepciones(contexto,parametros);
        stopWatch.stop();

        stopWatch.start("Cálculo de ISR");
        isrService.calcular(contexto, parametros, totalPercepciones);
        stopWatch.stop();


        stopWatch.start("Cálculo de conceptos Posteriores ISR");
        procesarConceptosPosterioresIsr(contexto, parametros, totalPercepciones);
        stopWatch.stop();

        /**
         * Es importante que, después de calcular el total de percepciones,
         * el ISR y los conceptos posteriores a ISR, se realicen los cálculos piramidados.
         */
        stopWatch.start("Cálculo de conceptos piramidados");
        nominaPercepcionesPiramidadasService.calcular(contexto, parametros, totalPercepciones);
        stopWatch.stop();

        stopWatch.start("Cálculo de deducciones");
        deduccionService.calcular(contexto, parametros);
        stopWatch.stop();

        stopWatch.start("Cálculo de ISR personalizado por Concepto");
        nominaConceptIsrPersonalizado.calcular(contexto, parametros, totalPercepciones,totalesService);
        stopWatch.stop();

        stopWatch.start("Consolidación de totales");
        totalesService._consolidarTotales(contexto,parametros);
        stopWatch.stop();

        stopWatch.start("Cálculo de conceptos no visibles en el recibo");
        nominaConceptoNoVisibleService.calcular(contexto, parametros, totalPercepciones);
        stopWatch.stop();

        stopWatch.start("Guardar resultado");
        guardarResultado(contexto, parametros);
        stopWatch.stop();


        LOGGER.debug("Procesamiento de nómina completado.");

    }

    protected abstract void procesarConceptosPosterioresIsr(NominaContexto ctx,ParametrosGlobalesNomina parametros,PercepcionesTotal totalPercepciones);
    protected abstract void cargarDatosAuxiliares(NominaContexto ctx,ParametrosGlobalesNomina parametros);
    protected abstract void guardarResultado(NominaContexto ctx,ParametrosGlobalesNomina parametros);

    
}

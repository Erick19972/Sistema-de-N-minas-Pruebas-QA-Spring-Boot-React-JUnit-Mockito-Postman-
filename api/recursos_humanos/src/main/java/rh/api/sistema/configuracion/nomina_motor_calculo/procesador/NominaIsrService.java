package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;

import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.ConceptoMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorIsrCalculatorService;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil.PercepcionesTotal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
public class NominaIsrService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NominaIsrService.class);

    private final NominaMotorIsrCalculatorService nominaMotorIsrCalculatorService;

    public static final String MENSAJE_LOG = "Total ISR calculado y agregado como deducción: [{}]";

    public void calcular(NominaContexto ctx, ParametrosGlobalesNomina parametros, PercepcionesTotal totalPercepciones) {
        LOGGER.debug("Inicio del cálculo de ISR desde configuración.");

        BigDecimal sumaPercepcionesGravablesConPlan = totalPercepciones.getSumaPercepcionesGravablesConPlan();

        BigDecimal totalIsr = BigDecimal.ZERO;

        BigDecimal isrConPlan = calcularIsrParaIngreso(sumaPercepcionesGravablesConPlan, parametros, "Percepciones Gravables Con Plan");
        totalIsr = totalIsr.add(isrConPlan);
  

        //Se aniaden cifras para el calculo de supervivencia antes de aplicarle el subsidio para el empleo
        ctx.setIsrConPlan(totalIsr);
  

        //<SUBSIDIO_EMPLEO>
      
        Mutable<BigDecimal> totalIsrRef = new Mutable<>(totalIsr);
    
        aplicarSubsidioEmpleo(parametros, sumaPercepcionesGravablesConPlan, totalIsrRef);
    
        totalIsr = totalIsrRef.getValue();
        //<SUBSIDIO_EMPLEO>

        agregarDeduccionIsr(ctx, parametros, totalIsr);

        LOGGER.debug(
            "Total ISR calculado [isrConPlan={}]",
            isrConPlan
        );
        LOGGER.debug(MENSAJE_LOG, totalIsr);
    }



    private BigDecimal calcularIsrParaIngreso(BigDecimal ingreso, ParametrosGlobalesNomina parametros, String descripcion) {
        BigDecimal isr = nominaMotorIsrCalculatorService
                .calcularIsrParaIngreso(ingreso.multiply(NominaConstants.DOS), parametros.getConfigIsrMensual())
                .divide(NominaConstants.DOS, NominaConstants.DECIMALES_CALCULO_ISR, NominaConstants.REDONDEO_CALCULO_ISR);

        LOGGER.debug("ISR [{}]: [{}]", descripcion, isr);
        return isr;
    }

    private void agregarDeduccionIsr(NominaContexto ctx, ParametrosGlobalesNomina parametros, BigDecimal totalIsr) {
        var conceptoIsr = ConceptoMapper.INSTANCE.clone(parametros.getDeduccionIsr());
        conceptoIsr.setMonto(totalIsr);
        ctx.addDeduccion(conceptoIsr);

        LOGGER.debug(MENSAJE_LOG, totalIsr);
    }

    private void aplicarSubsidioEmpleo(ParametrosGlobalesNomina parametros, BigDecimal sumaPercepcionesGravablesConPlan,
                                    Mutable<BigDecimal> totalIsr) {
        // Calcula el límite y el monto de subsidio aplicable (dividido entre dos)
        BigDecimal limite = parametros.getLimitePercepcionesGravablesMensualSubsidioEmpleo();
        BigDecimal sumaPorDos = sumaPercepcionesGravablesConPlan.multiply(NominaConstants.DOS);
        BigDecimal subsidioAplicable = parametros.getMontoSubsidioEmpleo()
                .divide(NominaConstants.DOS, NominaConstants.REDONDEO_CALCULO_ISR);

        // Aplica subsidio solo si corresponde
        if (sumaPorDos.compareTo(limite) <= 0) {
            totalIsr.setValue(totalIsr.getValue().subtract(subsidioAplicable).max(BigDecimal.ZERO));
        }
    }
    public class Mutable<T> {
        private T value;
        public Mutable(T value) { this.value = value; }
        public T getValue() { return value; }
        public void setValue(T value) { this.value = value; }
    }
}
package rh.api.sistema.configuracion.nomina_motor_calculo.conceptos;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores.SpELEvaluator;
import rh.api.sistema.configuracion.nomina_motor_calculo.exception.CalcularConceptoException;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;

/**
 * Implementación de {@link ICalcularConcepto} que utiliza SpEL (Spring Expression Language)
 * para evaluar expresiones dinámicas en el contexto de la nómina.
 * Esta clase emplea un evaluador de expresiones para calcular los valores basados en reglas definidas.
 */
@RequiredArgsConstructor
public class SpELCalcularConcepto implements ICalcularConcepto{

    /**
     * Expresión de regla que será evaluada mediante SpEL.
     */
    private final String regla;

    /**
     * Instancia de {@link SpELEvaluator} utilizada para evaluar expresiones en el contexto de nómina.
     */
    private final SpELEvaluator evaluador;

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal calcular(NominaContexto contexto, List<ConceptoDTO> lstConceptos,ParametrosGlobalesNomina parametrosGlobalesNomina) {
        if (regla == null || regla.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return evaluador.evaluar(regla, contexto,lstConceptos,parametrosGlobalesNomina);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal calcular(NominaContexto contexto,  List<ConceptoDTO> lstConceptos,Map<String, Object> variablesAdicionales,ParametrosGlobalesNomina parametrosGlobalesNomina) {
        if (regla == null || regla.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return evaluador.evaluar(regla, contexto,lstConceptos,variablesAdicionales,parametrosGlobalesNomina);
    }

    /**
     * Evalúa la regla inyectando variables adicionales y devuelve un mapa con el último valor y las variables solicitadas.
     */
    @Override
    public Map<String, Object> calcularConVariables(NominaContexto contexto, List<ConceptoDTO> lstConceptos,
            Map<String, Object> variablesAdicionales, ParametrosGlobalesNomina parametrosGlobalesNomina,
            List<String> varsToRetrieve) throws CalcularConceptoException {
        if (regla == null || regla.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        return evaluador.evaluarConVariables(regla, contexto, lstConceptos, variablesAdicionales, parametrosGlobalesNomina, varsToRetrieve);
    }

    /**
    * Evalúa la regla y devuelve un mapa con el último valor y las variables solicitadas.
    */
    @Override
    public Map<String, Object> calcularConVariables(NominaContexto contexto, List<ConceptoDTO> lstConceptos,
            ParametrosGlobalesNomina parametrosGlobalesNomina, List<String> varsToRetrieve)
            throws CalcularConceptoException {
        if (regla == null || regla.trim().isEmpty()) {
            return Collections.emptyMap();
        }

        return evaluador.evaluarConVariables(regla, contexto, lstConceptos, parametrosGlobalesNomina, varsToRetrieve);
    }

}

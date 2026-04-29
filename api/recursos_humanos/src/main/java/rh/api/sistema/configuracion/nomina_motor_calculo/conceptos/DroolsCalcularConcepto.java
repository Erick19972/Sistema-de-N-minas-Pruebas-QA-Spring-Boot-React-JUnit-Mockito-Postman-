package rh.api.sistema.configuracion.nomina_motor_calculo.conceptos;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores.DroolsExecutor;
import rh.api.sistema.configuracion.nomina_motor_calculo.exception.CalcularConceptoException;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;

/**
 * Implementación de {@link ICalcularConcepto} que utiliza Drools para calcular conceptos de nomina.
 * Esta clase emplea un ejecutor de reglas para procesar los datos en base a la lógica predefinida.
 */
@RequiredArgsConstructor
public class DroolsCalcularConcepto implements ICalcularConcepto{
    
    /**
     * Nombre de la regla que será evaluada dentro del motor Drools.
     */
    private final String regla;
    
    /**
     * Instancia de {@link DroolsExecutor} utilizada para ejecutar reglas de negocio en el contexto de nómina.
     */
    private final DroolsExecutor ejecutor;

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal calcular(NominaContexto contexto, List<ConceptoDTO> lstConceptos,ParametrosGlobalesNomina parametrosGlobalesNomina) throws CalcularConceptoException{
        if (regla == null || regla.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return ejecutor.ejecutarRegla(regla, contexto,lstConceptos,parametrosGlobalesNomina);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal calcular(NominaContexto contexto, List<ConceptoDTO> lstConceptos, Map<String, Object> variablesAdicionales,ParametrosGlobalesNomina parametrosGlobalesNomina) throws CalcularConceptoException{
        if (regla == null || regla.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return ejecutor.ejecutarRegla(regla, contexto,lstConceptos,variablesAdicionales,parametrosGlobalesNomina);
    }

    @Override
    public Map<String, Object> calcularConVariables(NominaContexto contexto, List<ConceptoDTO> lstConceptos,
            Map<String, Object> variablesAdicionales, ParametrosGlobalesNomina parametrosGlobalesNomina,
            List<String> varsToRetrieve) throws CalcularConceptoException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'evaluarConVariables'");
    }

    @Override
    public Map<String, Object> calcularConVariables(NominaContexto contexto, List<ConceptoDTO> lstConceptos,
            ParametrosGlobalesNomina parametrosGlobalesNomina, List<String> varsToRetrieve)
            throws CalcularConceptoException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'evaluarConVariables'");
    }
}

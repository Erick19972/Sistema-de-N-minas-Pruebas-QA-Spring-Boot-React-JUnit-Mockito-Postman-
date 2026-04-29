package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import java.math.BigDecimal;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.ConceptoMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil.PercepcionesTotal;

public class NominaSubsidioEmpleoIsr {
    public void calcular(NominaContexto ctx, ParametrosGlobalesNomina parametros, PercepcionesTotal totalPercepciones) {
        // Buscamos el concepto de ISR, si viene nulo , lo inicializamos
        ConceptoDTO conceptoIsr = ctx.buscarConceptoPorClaveEstatal(
                ctx.getResultadoNomina().getDeducciones(),
                parametros.getDeduccionIsr().getCodigoEstatal());
        if (conceptoIsr == null) {
            conceptoIsr = ConceptoMapper.INSTANCE.clone(parametros.getDeduccionIsr());
            conceptoIsr.setMonto(BigDecimal.ZERO);
        } else {

            // Calcula el límite y el monto de subsidio aplicable (dividido entre dos)
            BigDecimal limite = parametros.getLimitePercepcionesGravablesMensualSubsidioEmpleo();
            BigDecimal sumaPorDos = NominaConstants.DOS;//sumaPercepcionesGravablesConPlan.multiply(NominaConstants.DOS);
            BigDecimal subsidioAplicable = parametros.getMontoSubsidioEmpleo()
                    .divide(NominaConstants.DOS, NominaConstants.REDONDEO_CALCULO_ISR);

            // Aplica subsidio solo si corresponde
            if (sumaPorDos.compareTo(limite) <= 0) {
                conceptoIsr.setMonto(conceptoIsr.getMonto().subtract(subsidioAplicable).max(BigDecimal.ZERO));
            }

            // conceptoIsr.getMonto()
        }
    }
}

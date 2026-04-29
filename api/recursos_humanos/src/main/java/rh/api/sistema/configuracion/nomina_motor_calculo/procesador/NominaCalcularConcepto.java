package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.config.ConceptoCalculadorFactory;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.SpELVariables;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoRegla;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.exception.CalcularConceptoException;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.BigDecimalUtils;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil.PercepcionesTotal;

@Service
@RequiredArgsConstructor
@Slf4j
public class NominaCalcularConcepto {

        private final ConceptoCalculadorFactory conceptoCalculadorFactory;

        /**
         * Calcula el monto de un concepto de nómina utilizando una regla SpEL o Drools,
         * enriquecido con variables adicionales
         * obtenidas de percepciones acumuladas y valores previamente calculados como
         * ISR.
         *
         * <p>
         * Este método construye un mapa de variables adicionales basado en los valores
         * del objeto {@link PercepcionesTotal}
         * y del {@link NominaContexto}, incluyendo montos de tabuladores, ISR,
         * percepciones gravables e ISSSTEZAC.
         * Estas variables son inyectadas en el contexto de evaluación para su uso
         * dentro de la expresión o regla definida.
         * </p>
         *
         * <p>
         * Si {@code tipoRegla} es nulo, se asume que no hay regla aplicable y se
         * retorna {@link BigDecimal#ZERO}.
         * </p>
         *
         * @param ctx                      Objeto {@link NominaContexto} que contiene
         *                                 datos de cálculo como empleado, plaza, ISR,
         *                                 etc.
         * @param conceptos                Lista de {@link ConceptoDTO} disponibles en
         *                                 la nómina, útiles para reglas condicionales o
         *                                 de acumulación.
         * @param totalPercepciones        Acumulados generales de percepciones:
         *                                 tabuladores, percepciones gravables,
         *                                 ISSSTEZAC, etc.
         * @param tipoRegla                Tipo de regla a aplicar (SPEL, DROOLS,
         *                                 VALOR_FIJO, etc.).
         * @param contenidoRegla           Contenido de la regla como expresión SpEL o
         *                                 bloque DRL según el tipo de regla.
         * @param parametrosGlobalesNomina Parámetros comunes y constantes del ejercicio
         *                                 fiscal actual (UMA, ISR, topes, etc.).
         *
         * @return Monto calculado para el concepto, redondeado según configuración
         *         global. Nunca {@code null}.
         */
        public BigDecimal calcularMontoConcepto(NominaContexto ctx,
                        List<ConceptoDTO> conceptos,
                        PercepcionesTotal totalPercepciones,
                        TipoRegla tipoRegla,
                        String contenidoRegla,
                        BigDecimal monto,
                        ParametrosGlobalesNomina parametrosGlobalesNomina) {

                if (tipoRegla == null) {
                        return BigDecimal.ZERO;
                }

                Map<String, Object> variablesAdicionales = buildVariablesAdicionales(ctx, totalPercepciones, monto);

                var calculador = conceptoCalculadorFactory.of(tipoRegla,contenidoRegla);

                BigDecimal importe = calculador.calcular(ctx, conceptos, variablesAdicionales,
                                        parametrosGlobalesNomina);
                return (importe != null)
                        ? importe.setScale(NominaConstants.DECIMALES_CALCULO_CONCEPTOS,
                                                        NominaConstants.REDONDEO_CALCULO_CONCEPTOS)
                        : BigDecimal.ZERO;
      
        }


        /**
         * Construye el mapa de variables adicionales que se inyectarán al contexto
         * SpEL.
         */
        private Map<String, Object> buildVariablesAdicionales(NominaContexto ctx,
                        PercepcionesTotal totalPercepciones,
                        BigDecimal monto) {

                Map<String, Object> variablesAdicionales = new HashMap<>();

                variablesAdicionales.put(SpELVariables.P_TABULARES_PLAN,
                                BigDecimalUtils.nvl(totalPercepciones.getSumaTabuladoresPlan()));
                variablesAdicionales.put(SpELVariables.P_TABULARES_SIN_PLAN,
                                BigDecimalUtils.nvl(totalPercepciones.getSumaTabuladoresSinPlan()));
                variablesAdicionales.put(SpELVariables.P_ISR_PLAN, BigDecimalUtils.nvl(ctx.getIsrConPlan()));
                variablesAdicionales.put(SpELVariables.P_TOTAL_PERCEPCIONES_ISSSTEZAC,
                                BigDecimalUtils.nvl(totalPercepciones.getSumaIsssteZac()));
                variablesAdicionales.put(SpELVariables.P_TOTAL_PERCEPCIONES_GRAVABLES,
                                BigDecimalUtils.nvl(totalPercepciones.getSumaPercepcionesGravablesConPlan()));
                variablesAdicionales.put(SpELVariables.P_TOTAL_PERCEPCIONES_GRAVABLES_SIN_PLAN,
                                BigDecimalUtils.nvl(totalPercepciones.getSumaPercepcionesGravablesSinPlan()));
                variablesAdicionales.put(SpELVariables.P_MONTO_CONCEPTO,
                                BigDecimalUtils.nvl(monto));

                return variablesAdicionales;
        }


        /**
         * Calcula el monto de un concepto de nómina utilizando la regla proporcionada,
         * sin inyectar variables adicionales.
         *
         * <p>
         * Este método delega el cálculo a un {@link ConceptoCalculador} correspondiente
         * al {@code tipoRegla},
         * sin preparar un mapa de variables externas. Se asume que toda la información
         * necesaria está contenida
         * dentro del {@link NominaContexto}, los {@link ConceptoDTO} y los
         * {@link ParametrosGlobalesNomina}.
         * </p>
         *
         * <p>
         * Si {@code tipoRegla} es nulo, se retorna {@link BigDecimal#ZERO}.
         * </p>
         *
         * @param ctx                      Objeto {@link NominaContexto} que contiene
         *                                 los datos del empleado y la nómina actual.
         * @param conceptos                Lista de conceptos de nómina disponibles para
         *                                 este cálculo.
         * @param tipoRegla                Tipo de regla a aplicar (por ejemplo, SPEL,
         *                                 DROOLS).
         * @param contenidoRegla           La regla como texto (SpEL, DRL o valor
         *                                 literal).
         * @param parametrosGlobalesNomina Parámetros comunes globales del cálculo (UMA,
         *                                 ISR, factores, etc.).
         *
         * @return Monto calculado para el concepto. Si el resultado es {@code null}, se
         *         retorna {@link BigDecimal#ZERO}.
         */
        public BigDecimal calcularMontoConcepto(NominaContexto ctx,
                        List<ConceptoDTO> conceptos,
                        TipoRegla tipoRegla,
                        String contenidoRegla,
                        BigDecimal monto,
                        ParametrosGlobalesNomina parametrosGlobalesNomina) {
                Map<String, Object> variablesAdicionales = new HashMap<>();
                variablesAdicionales.put(SpELVariables.P_MONTO_CONCEPTO,
                        BigDecimalUtils.nvl(monto));
                if (tipoRegla != null) {
                        var calculador = conceptoCalculadorFactory.of(
                                        tipoRegla,
                                        contenidoRegla);

                        BigDecimal importe = calculador.calcular(ctx, conceptos,variablesAdicionales, parametrosGlobalesNomina);
                        return (importe != null)
                                        ? importe.setScale(NominaConstants.DECIMALES_CALCULO_CONCEPTOS,
                                                        NominaConstants.REDONDEO_CALCULO_CONCEPTOS)
                                        : BigDecimal.ZERO;
                } else {
                        return BigDecimal.ZERO;
                }
        }

        public Map<String, Object> calcularMontoConceptoConVariables(NominaContexto ctx,
                        List<ConceptoDTO> conceptos,
                        PercepcionesTotal totalPercepciones,
                        TipoRegla tipoRegla,
                        String contenidoRegla,
                        BigDecimal monto,
                        ParametrosGlobalesNomina parametrosGlobalesNomina,
                        List<String> varsToRetrieve) throws CalcularConceptoException {

                if (tipoRegla == null) {
                        return Collections.emptyMap();
                }

                Map<String, Object> variablesAdicionales = buildVariablesAdicionales(ctx, totalPercepciones, monto);

                var calculador = conceptoCalculadorFactory.of(tipoRegla, contenidoRegla);

                Map<String, Object> result = calculador.calcularConVariables(ctx, conceptos, variablesAdicionales,
                                parametrosGlobalesNomina,varsToRetrieve);

                 // Normalizar monto final si está presente
                BigDecimal importe = (BigDecimal) result.getOrDefault(SpELVariables.R_MONTO_CONCEPTO, BigDecimal.ZERO);

                if (importe == null) {
                        importe = BigDecimal.ZERO;
                }

                result.put(SpELVariables.R_MONTO_CONCEPTO,
                        importe.setScale(NominaConstants.DECIMALES_CALCULO_CONCEPTOS,
                                        NominaConstants.REDONDEO_CALCULO_CONCEPTOS));

                return result;
        }

}

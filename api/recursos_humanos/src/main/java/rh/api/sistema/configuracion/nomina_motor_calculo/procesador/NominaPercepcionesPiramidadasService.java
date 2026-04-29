package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoCalculo;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoReferenciaEconomica;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores.SpELTrace;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorIsrCalculatorService;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.BigDecimalUtils;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil.PercepcionesTotal;

@Service
@RequiredArgsConstructor
public class NominaPercepcionesPiramidadasService {
        private static final Logger LOGGER = LoggerFactory.getLogger(NominaPercepcionesPiramidadasService.class);

        private final NominaCalcularConcepto nominaCalcularConcepto;

        private final NominaMotorIsrCalculatorService nominaMotorIsrCalculatorService;

        public void calcular(NominaContexto ctx, ParametrosGlobalesNomina parametros,
                        PercepcionesTotal totalPercepciones) {

                // ISR sin conceptos piramidados
                BigDecimal isrAcumulado = BigDecimalUtils.nvl(ctx.getIsrConPlan());

                // Percepciones Gravables
                BigDecimal baseGravableAcumulada = BigDecimalUtils
                                .nvl(totalPercepciones.getSumaPercepcionesGravablesConPlan());


                if (ctx.getResultadoNomina().getPercepcionesPiramidalMensual() != null &&
                        !ctx.getResultadoNomina().getPercepcionesPiramidalMensual().isEmpty() ) {
                        List<ConceptoDTO> piramidales = ctx.getResultadoNomina().getPercepcionesPiramidalMensual();

                        // Orden de ejecución (null primero)
                        piramidales.sort(Comparator.comparing(
                                        ConceptoDTO::getOrdenEjecucion,
                                        Comparator.nullsFirst(Integer::compareTo)));

                        for (ConceptoDTO concepto : piramidales) {
                                // Exento aplicable (acotado al monto neto del concepto)
                                BigDecimal netoConcepto = calcularMontoNeto(ctx,
                                ctx.getResultadoNomina().getPercepciones(),
                                concepto,
                                parametros
                                );
                                BigDecimal exentoTeorico = calcularExento(concepto, parametros);
                                BigDecimal exentoAplicable = exentoTeorico.min(netoConcepto.max(BigDecimal.ZERO));

                                // Base gravable con el concepto actual
                                BigDecimal baseGravableConConcepto = baseGravableAcumulada
                                                .add(netoConcepto.subtract(exentoAplicable));

                                // ISR con el concepto integrado
                                BigDecimal isrNuevo = calcularIsr(baseGravableConConcepto, parametros,
                                                "Percepciones Gravables + Concepto piramidado");

                                // Monto bruto del concepto piramidado = neto + delta ISR
                                BigDecimal montoPiramidado = netoConcepto.add(isrNuevo.subtract(isrAcumulado));
                                concepto.setMonto(montoPiramidado);

                                // Actualizar acumulados para el siguiente concepto
                                baseGravableAcumulada = baseGravableAcumulada.add(montoPiramidado);
                                isrAcumulado = isrNuevo;

                                LOGGER.debug("MONTO PIRAMIDADO [{} - {}]: {}", concepto.getCodigoEstatal(),
                                                concepto.getDescripcion(), montoPiramidado);
                        }

                        ctx.setIsrPiramidado(isrAcumulado);
                }

        }

        /**
         * Calcula el neto del concepto:
         * - Si es por fórmula, ejecuta la regla y redondea con las constantes del
         * dominio.
         * - Si es monto directo, usa el valor (o 0 si es nulo).
         */
        private BigDecimal calcularMontoNeto(NominaContexto ctx,
                        List<ConceptoDTO> percepciones,
                        ConceptoDTO concepto,
                        ParametrosGlobalesNomina parametros) {
                LOGGER.debug("Calculando Percepcion: {}", concepto);

                BigDecimal importe;
                if (TipoCalculo.FORMULA_CONCEPTO.equals(concepto.getTipoCalculo())) {
                        importe = nominaCalcularConcepto.calcularMontoConcepto(ctx,percepciones,concepto.getTipoRegla(),concepto.getContenidoRegla(),concepto.getMonto(),parametros);
                        String trace = SpELTrace.getTrace();
                        if (trace != null && !trace.isBlank()) {
                        concepto.getTraces().add(trace);
                        }
                } else {
                        importe = BigDecimalUtils.nvl(concepto.getMonto());
                }

                LOGGER.debug("Percepcion [{}] calculada con monto [{}]", concepto.getCodigoEstatal(), importe);
                return importe;
        }

        /**
         * Calcula el monto exento teórico del concepto según su referencia económica.
         * No valida tope contra el neto (eso se hace en el método principal).
         */
        private BigDecimal calcularExento(ConceptoDTO concepto, ParametrosGlobalesNomina parametros) {
                if (!Boolean.TRUE.equals(concepto.getIsrParcialmenteExento())) {
                        return BigDecimal.ZERO;
                }
                BigDecimal factor = BigDecimalUtils.nvl(concepto.getValorReferenciaEconomicaExenta());
                if (concepto.getTipoReferenciaEconomicaExenta() == TipoReferenciaEconomica.UMA) {
                        return factor.multiply(BigDecimalUtils.nvl(parametros.getMontoUma()));
                } else if (concepto.getTipoReferenciaEconomicaExenta() == TipoReferenciaEconomica.SALARIO_MINIMO) {
                        return factor.multiply(BigDecimalUtils.nvl(parametros.getMontoSalarioMinimo()));
                }
                return BigDecimal.ZERO;
        }

        private BigDecimal calcularIsr(BigDecimal ingreso, ParametrosGlobalesNomina parametros,
                        String descripcion) {
                BigDecimal isr = nominaMotorIsrCalculatorService
                                .calcularIsrParaIngreso(ingreso.multiply(NominaConstants.DOS),
                                                parametros.getConfigIsrMensual())
                                .divide(NominaConstants.DOS, NominaConstants.DECIMALES_CALCULO_ISR,
                                                NominaConstants.REDONDEO_CALCULO_ISR);
                if (isr == null) {
                        isr = BigDecimal.ZERO;
                }
                LOGGER.debug("ISR [{}]: [{}]", descripcion, isr);
                return isr;
        }
}

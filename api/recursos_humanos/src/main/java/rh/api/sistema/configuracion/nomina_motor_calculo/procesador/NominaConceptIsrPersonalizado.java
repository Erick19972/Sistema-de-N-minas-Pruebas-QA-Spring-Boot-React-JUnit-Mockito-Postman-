package rh.api.sistema.configuracion.nomina_motor_calculo.procesador;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.SpELVariables;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoRegla;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores.SpELTrace;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.ConceptoMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.BigDecimalUtils;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaAcumuladoresUtil.PercepcionesTotal;

@Service
@RequiredArgsConstructor
@Slf4j
public class NominaConceptIsrPersonalizado {

        private final NominaCalcularConcepto nominaCalcularConcepto;
        /**
         * Recalcula el ISR personalizado por concepto dentro del contexto de nómina y actualiza los totales consolidados.
         *
         * <p>Este método identifica las percepciones con reglas ISR personalizadas, evalúa las fórmulas
         * asociadas mediante el motor de cálculo configurado (por ejemplo, SpEL o Drools), actualiza
         * el monto de cada concepto y acumula el resultado de ISR al concepto de deducción correspondiente.</p>
         *
         * <p>Durante el proceso también se invoca al servicio {@link NominaTotalesService} para
         * consolidar los totales de percepciones y deducciones en el contexto de nómina, garantizando
         * que las fórmulas que dependan de dichos totales trabajen con valores actualizados.</p>
         *
         * <p>Flujo general:</p>
         * <ol>
         *   <li>Verifica si existen percepciones con ISR personalizado en el resultado de nómina.</li>
         *   <li>Recupera (o inicializa, si no existe) el concepto de deducción ISR configurado en {@code parametros}.</li>
         *   <li>Para cada percepción con ISR personalizado:
         *     <ul>
         *       <li>Ejecuta la fórmula personalizada mediante 
         *           {@link NominaCalcularConcepto#calcularMontoConceptoConVariables(NominaContexto, List, PercepcionesTotal, TipoRegla, String, BigDecimal, ParametrosGlobalesNomina, List)}, 
         *           solicitando las variables de salida {@link SpELVariables#R_MONTO_CONCEPTO} y {@link SpELVariables#R_ISR}.</li>
         *       <li>Si el cálculo devuelve un nuevo monto del concepto distinto de cero, se actualiza en el {@link ConceptoDTO} correspondiente.</li>
         *       <li>Si el cálculo devuelve un valor de ISR distinto de cero, se acumula al monto del concepto de deducción ISR global.</li>
         *       <li>Después de cada iteración, se invoca {@link NominaTotalesService#consolidarTotales(NominaContexto, ParametrosGlobalesNomina)}
         *           para mantener los totales actualizados en el contexto.</li>
         *     </ul>
         *   </li>
         * </ol>
         *
         * <p>El método no retorna ningún valor, ya que modifica directamente los objetos
         * dentro del {@link NominaContexto}, afectando los montos de percepciones,
         * deducciones e ISR acumulado.</p>
         *
         * @param ctx                 Contexto de nómina que contiene la información del cálculo,
         *                            incluyendo conceptos, deducciones y resultados previos.
         * @param parametros           Conjunto de parámetros globales del cálculo de nómina
         *                            (UMA, salario mínimo, conceptos base, reglas globales, etc.).
         * @param totalPercepciones   Totales acumulados de percepciones (gravables, exentas,
         *                            ISSSTEZAC, tabuladores, etc.) utilizados para las fórmulas.
         * @param totalesService      Servicio encargado de recalcular y consolidar los totales
         *                            en el contexto de nómina después de cada iteración de cálculo.
         *
         * @see SpELVariables#R_MONTO_CONCEPTO
         * @see SpELVariables#R_ISR
         * @see #getResultadoIsr(Map)
         * @see NominaCalcularConcepto#calcularMontoConceptoConVariables(NominaContexto, List, PercepcionesTotal, TipoRegla, String, BigDecimal, ParametrosGlobalesNomina, List)
         * @see NominaTotalesService#consolidarTotales(NominaContexto, ParametrosGlobalesNomina)
         */
        public void calcular(NominaContexto ctx, ParametrosGlobalesNomina parametros,
                        PercepcionesTotal totalPercepciones,
                        NominaTotalesService totalesService) {

                if (ctx.getResultadoNomina().getPercepcionesIsrPersonalizado() != null &&
                                !ctx.getResultadoNomina().getPercepcionesIsrPersonalizado().isEmpty()) {
                        //Buscamos el concepto de ISR, si viene nulo , lo inicializamos
                        ConceptoDTO conceptoIsr = ctx.buscarConceptoPorClaveEstatal(
                                        ctx.getResultadoNomina().getDeducciones(),
                                        parametros.getDeduccionIsr().getCodigoEstatal());
                        if (conceptoIsr == null) {
                                conceptoIsr = ConceptoMapper.INSTANCE.clone(parametros.getDeduccionIsr());
                                conceptoIsr.setMonto(BigDecimal.ZERO);
                        }

                        //Recuperamos los conceptos que tienen ISR Personalizado
                        List<ConceptoDTO> conceptos = ctx.getResultadoNomina().getPercepcionesIsrPersonalizado();
                        //Definimos las variables que vamos a recuperar  , una vez ejecutada la formula
                        List<String> varsToRetrieve = Arrays.asList(SpELVariables.R_MONTO_CONCEPTO,SpELVariables.R_ISR);
                        for (ConceptoDTO concepto : conceptos) {
                                Map<String, Object>  calculoConcepto = nominaCalcularConcepto.calcularMontoConceptoConVariables(ctx,
                                                parametros.getConceptos(),
                                                totalPercepciones,
                                                concepto.getTipoReglaIsrPersonalizado() ,
                                                concepto.getContenidoReglaIsrPersonalizado(),
                                                concepto.getMonto(),
                                                parametros,
                                                varsToRetrieve);
                                String conceptoHeader = "Concepto: " + concepto.getCodigoEstatal() + "\n\n";
                                String traceContent = SpELTrace.getTrace();

                                if (traceContent != null && !traceContent.isBlank()) {
                                        conceptoIsr.getTraces().add(conceptoHeader + traceContent);
                                }
                                //Recuperamos el nuevo monto del concepto, si es que aplica
                                BigDecimal nuevoMontoConcepto = (BigDecimal) calculoConcepto.getOrDefault(
                                        SpELVariables.R_MONTO_CONCEPTO, BigDecimal.ZERO);

                                if (nuevoMontoConcepto != null && BigDecimal.ZERO.compareTo(nuevoMontoConcepto) != 0) {
                                        concepto.setMonto(nuevoMontoConcepto);
                                }
                                
                                //Recuperamos el nuevo monto del ISR
                                BigDecimal montoIsr = getResultadoIsr(calculoConcepto);
                                if (montoIsr != null && BigDecimal.ZERO.compareTo(montoIsr) != 0) {
                                        BigDecimal nuevoMontoIsr = BigDecimalUtils.nvl(conceptoIsr.getMonto()).add(montoIsr);
                                        conceptoIsr.setMonto(nuevoMontoIsr);
                                        log.debug("RECALCULO DE ISR - ANTERIOR:{} , NUEVO MONTO ACUMULAR:{}, TOTAL: {}",
                                                conceptoIsr.getMonto(), calculoConcepto, nuevoMontoIsr);
                                }

                                //Consolidamos los totales por si alguna formula los ocupa
                                totalesService.consolidarTotales(ctx, parametros);
                        }

                }
        }

        /**
         * Obtiene de forma segura el resultado del cálculo de ISR (Impuesto Sobre la Renta)
         * desde un mapa de resultados producido por la evaluación de una expresión SpEL.
         *
         * <p>La búsqueda se realiza en dos pasos:
         * <ul>
         *   <li>Primero intenta obtener el valor bajo la clave {@link SpELVariables#R_ISR}.</li>
         *   <li>Si no existe o no es un {@link BigDecimal}, intenta obtener el valor bajo
         *       {@link SpELVariables#R_LAST_VALUE} (último valor evaluado).</li>
         * </ul>
         *
         * <p>En caso de no encontrar ninguno de los dos valores o que no sean de tipo
         * {@link BigDecimal}, devuelve {@code BigDecimal.ZERO} como valor seguro por defecto.
         *
         * @param result Mapa de resultados devuelto por la evaluación de una expresión SpEL,
         *               típicamente obtenido de métodos como
         *               {@code evaluateScriptAndReturnVars}.
         *
         * @return El valor del ISR como {@link BigDecimal}, o {@code BigDecimal.ZERO} si no
         *         se encontró un valor válido.
         */
        private BigDecimal getResultadoIsr(Map<String, Object> result) {
                Object isr = result.get(SpELVariables.R_ISR);
                if (isr instanceof BigDecimal bd) {
                        return bd.setScale(NominaConstants.DECIMALES_CALCULO_CONCEPTOS,
                                                        NominaConstants.REDONDEO_CALCULO_CONCEPTOS);
                }
                // fallback a R_LAST_VALUE
                Object last = result.get(SpELVariables.R_LAST_VALUE);
                if (last instanceof BigDecimal bd) {
                        return bd.setScale(NominaConstants.DECIMALES_CALCULO_CONCEPTOS,
                                                        NominaConstants.REDONDEO_CALCULO_CONCEPTOS);
                }
                return BigDecimal.ZERO; // valor seguro por defecto
        }

}

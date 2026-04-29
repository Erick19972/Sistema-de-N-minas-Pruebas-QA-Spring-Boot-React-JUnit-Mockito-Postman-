package rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.SpELVariables;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorPercepcionDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.PlazaEmpleadoPuestoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.exception.CalcularConceptoException;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaContexto;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ParametrosGlobalesNomina;

/**
 * Componente encargado de evaluar expresiones SpEL en el contexto de nómina.
 * <p>
 * Provee métodos para:
 * <ul>
 *   <li>Construir un {@link StandardEvaluationContext} con variables de percepciones y modelo de plaza.</li>
 *   <li>Evaluar una expresión SpEL sobre dicho contexto y retornar un {@link BigDecimal}.</li>
 * </ul>
 * </p>
 */
@Component
@Slf4j
public class SpELEvaluator {

    Logger LOGGER = LoggerFactory.getLogger(SpELEvaluator.class);


    /**
     * Parser de expresiones SpEL
     */
    private final ExpressionParser parser = new SpelExpressionParser();

    /**
     * Evalúa una expresión (que puede contener bloques IF/ELSE) en tiempo de ejecución
     * utilizando SpEL, sobre un contexto de nómina y un listado de percepciones.
     * <p>
     * Primero valida que la expresión y el contexto no sean nulos ni vacíos. Luego:
     * <ol>
     *   <li>Convierte la lista de conceptos a una lista no nula (vacía si es null).</li>
     *   <li>Crea un {@link StandardEvaluationContext} a partir del {@code contexto} y las percepciones.</li>
     *   <li>Registra en log la regla original y la versión traducida mediante
     *       {@link IfToSpELParser#translateToSpEL(String)}.</li>
     *   <li>Compila la expresión SpEL y la evalúa sobre el contexto, devolviendo un {@link BigDecimal}.</li>
     * </ol>
     *
     * @param expresion   Cadena de texto que representa la regla a evaluar. Puede contener
     *                    bloques IF/ELSE en formato de texto plano. No puede ser nula ni vacía.
     * @param contexto    Objeto {@link NominaContexto} que contiene los datos del cálculo de nómina.
     *                    No puede ser nulo, pues de él se extraen variables y percepciones para SpEL.
     * @param lstConceptos Lista opcional de {@link ConceptoDTO} que agrupa las percepciones
     *                    a inyectar en el contexto. Si se pasa {@code null}, se utilizará una lista vacía.
     * @param parametrosGlobalesNomina Conjunto de parámetros globales utilizados por el motor de nómina, tales como UMA,
     *                                 salario mínimo, tablas ISR, factores estatales, etc. No puede ser {@code null}
     *                                 si la regla accede a ellos.
     * @return Resultado de la evaluación de la expresión, como un {@link BigDecimal}.
     *
     * @throws IllegalArgumentException si {@code expresion} es nula o está vacía.
     * @throws IllegalArgumentException si {@code contexto} es nulo.
     */
    public BigDecimal evaluar(String expresion, NominaContexto contexto,List<ConceptoDTO> lstConceptos,ParametrosGlobalesNomina parametrosGlobalesNomina)  throws CalcularConceptoException{
        return ejecutarConTrace(expresion, contexto, lstConceptos, null, parametrosGlobalesNomina,
            ctx -> SpELScriptExecutor.evaluateScript(parser, ctx, expresion));

    }

    /**
     * Evalúa una expresión (que puede contener bloques IF/ELSE) en tiempo de ejecución
     * utilizando SpEL, sobre un contexto de nómina y un listado de percepciones.
     * <p>
     * Primero valida que la expresión y el contexto no sean nulos ni vacíos. Luego:
     * <ol>
     *   <li>Convierte la lista de conceptos a una lista no nula (vacía si es null).</li>
     *   <li>Crea un {@link StandardEvaluationContext} a partir del {@code contexto} y las percepciones.</li>
     *   <li>Registra en log la regla original y la versión traducida mediante
     *       {@link IfToSpELParser#translateToSpEL(String)}.</li>
     *   <li>Compila la expresión SpEL y la evalúa sobre el contexto, devolviendo un {@link BigDecimal}.</li>
     * </ol>
     *
     * @param expresion   Cadena de texto que representa la regla a evaluar. Puede contener
     *                    bloques IF/ELSE en formato de texto plano. No puede ser nula ni vacía.
     * @param contexto    Objeto {@link NominaContexto} que contiene los datos del cálculo de nómina.
     *                    No puede ser nulo, pues de él se extraen variables y percepciones para SpEL.
     * @param lstConceptos Lista opcional de {@link ConceptoDTO} que agrupa las percepciones
     *                    a inyectar en el contexto. Si se pasa {@code null}, se utilizará una lista vacía.
     * @param variablesAdicionales Mapa con variables auxiliares que se desean inyectar manualmente en el contexto SpEL.
     *                              Las claves del mapa son los nombres de las variables y los valores pueden ser de cualquier tipo.
     *                              Útil para incluir datos calculados previamente o dependencias externas no contenidas en el contexto.
     *                              Puede ser {@code null} si no se requieren variables adicionales.
     * @param parametrosGlobalesNomina Conjunto de parámetros globales utilizados por el motor de nómina, tales como UMA,
     *                                 salario mínimo, tablas ISR, factores estatales, etc. No puede ser {@code null}
     *                                 si la regla accede a ellos.
     * @return Resultado de la evaluación de la expresión, como un {@link BigDecimal}.
     *
     * @throws IllegalArgumentException si {@code expresion} es nula o está vacía.
     * @throws IllegalArgumentException si {@code contexto} es nulo.
     */
    public BigDecimal evaluar(String expresion, NominaContexto contexto,List<ConceptoDTO> lstConceptos, Map<String, Object> variablesAdicionales,ParametrosGlobalesNomina parametrosGlobalesNomina) throws CalcularConceptoException {
        return ejecutarConTrace(expresion, contexto, lstConceptos, variablesAdicionales, parametrosGlobalesNomina,
                    ctx -> SpELScriptExecutor.evaluateScript(parser, ctx, expresion));
    }

    /**
     * Evalúa una expresión SpEL (Spring Expression Language) utilizando un contexto de nómina
     * y una lista de conceptos, y devuelve un mapa con las variables solicitadas junto con
     * el último valor evaluado bajo la clave especial "R_LAST_VALUE".
     *
     * Este método sobrecargado no utiliza variables adicionales externas al contexto de nómina.
     *
     * @param expresion La expresión SpEL a evaluar. Puede incluir operaciones matemáticas,
     *                  condicionales (if/else), y referencias a variables del contexto.
     * @param contexto Objeto {@link NominaContexto} que contiene los datos de cálculo
     *                 (empleado, plaza, parámetros de puesto, etc.).
     * @param lstConceptos Lista de conceptos {@link ConceptoDTO} que pueden ser utilizados como
     *                     variables de entrada en la expresión.
     * @param parametrosGlobalesNomina Parámetros globales de nómina como UMA, tablas ISR,
     *                                 subsidios, factores de cálculo, etc.
     * @param varsToRetrieve Lista de nombres de variables específicas que se desea obtener del
     *                        contexto después de evaluar la expresión.
     * @return Un mapa con las variables solicitadas y la clave especial "R_LAST_VALUE"
     *         que contiene el resultado final de la evaluación de la expresión.
     *
     * @throws CalcularConceptoException si ocurre un error durante la evaluación de la expresión,
     *         como una variable inexistente o una expresión mal formada.
     */
    public Map<String, Object> evaluarConVariables(
        String expresion,
        NominaContexto contexto,
        List<ConceptoDTO> lstConceptos,
        ParametrosGlobalesNomina parametrosGlobalesNomina,
        List<String> varsToRetrieve
        ) throws CalcularConceptoException {
            return ejecutarConTrace(expresion, contexto, lstConceptos, null, parametrosGlobalesNomina,
                    ctx -> SpELScriptExecutor.evaluateScriptAndReturnVars(parser, ctx, expresion, varsToRetrieve));
        }

        /**
     * Evalúa una expresión SpEL (Spring Expression Language) utilizando un contexto de nómina,
     * una lista de conceptos y un mapa de variables adicionales externas. Devuelve un mapa
     * con las variables solicitadas junto con el valor resultante bajo la clave "R_LAST_VALUE".
     *
     * Este método permite extender el contexto de evaluación con variables adicionales
     * personalizadas (por ejemplo, resultados de reglas previas, constantes específicas, etc.).
     *
     * @param expresion La expresión SpEL a evaluar. Puede incluir lógica compleja, condiciones,
     *                  funciones personalizadas, y acceso a variables del contexto.
     * @param contexto Objeto {@link NominaContexto} que encapsula el contexto de evaluación de la nómina.
     * @param lstConceptos Lista de conceptos {@link ConceptoDTO} (percepciones y deducciones)
     *                     que pueden ser utilizados como variables en la expresión.
     * @param variablesAdicionales Mapa opcional de variables adicionales que serán inyectadas
     *                              directamente en el contexto de evaluación.
     * @param parametrosGlobalesNomina Parámetros de nómina como UMA, tablas ISR, subsidios, etc.
     * @param varsToRetrieve Lista de nombres de variables que se desea recuperar del contexto
     *                        después de ejecutar la expresión.
     * @return Mapa con las variables solicitadas y el valor de la expresión bajo la clave "R_LAST_VALUE".
     *
     * @throws CalcularConceptoException si ocurre un error durante la evaluación, como referencias
     *         inválidas a variables, errores sintácticos en la expresión, o errores en los datos del contexto.
     */
    public Map<String, Object> evaluarConVariables(
                String expresion,
                NominaContexto contexto,
                List<ConceptoDTO> lstConceptos,
                Map<String, Object> variablesAdicionales,
                ParametrosGlobalesNomina parametrosGlobalesNomina,
                List<String> varsToRetrieve
        ) throws CalcularConceptoException {
            return ejecutarConTrace(expresion, contexto, lstConceptos, variablesAdicionales, parametrosGlobalesNomina,
                    ctx -> SpELScriptExecutor.evaluateScriptAndReturnVars(parser, ctx, expresion, varsToRetrieve));
    }


    // --------------------------------------------------------
    // Interno
    // --------------------------------------------------------


    /**
     * Envuelve la ejecución de la evaluación en un bloque de trazabilidad.
     *
     * Cada evaluación genera automáticamente la bitácora completa en {@link SpELTrace}.
     */
    private <T> T ejecutarConTrace(String expresion,
                                   NominaContexto contexto,
                                   List<ConceptoDTO> lstConceptos,
                                   Map<String, Object> variablesAdicionales,
                                   ParametrosGlobalesNomina parametrosGlobalesNomina,
                                   Function<StandardEvaluationContext, T> evaluator)
            throws CalcularConceptoException {

        SpELTrace.enable();
        try {
            T result = ejecutarEvaluacion(expresion, contexto, lstConceptos, variablesAdicionales, parametrosGlobalesNomina, evaluator);
            SpELTrace.log("R_LAST_VALUE", result);
            return result;
        } finally {
            SpELTrace.disable();
        }
    }

    /**
     * Ejecuta de forma segura la evaluación de una expresión SpEL (Spring Expression Language)
     * dentro de un contexto de nómina usando un {@link StandardEvaluationContext} enriquecido
     * con variables propias del cálculo, conceptos y variables adicionales.
     *
     * Esta función encapsula la construcción del contexto de evaluación y la invocación
     * del evaluador proporcionado, manejando adecuadamente las excepciones que pudieran ocurrir.
     *
     * @param <T> Tipo genérico del resultado esperado al evaluar la expresión.
     * @param expresion La expresión SpEL a evaluar. Debe ser una cadena válida y no vacía.
     * @param contexto Objeto {@link NominaContexto} que proporciona la información base del empleado,
     *                 plaza, puesto y demás datos necesarios para construir el contexto de evaluación.
     * @param lstConceptos Lista de conceptos ({@link ConceptoDTO}) que pueden ser utilizados como
     *                     variables en la expresión (por ejemplo, percepciones/deducciones anteriores).
     *                     Si es nula, se usará una lista vacía.
     * @param variablesAdicionales Mapa opcional de variables adicionales que se inyectan directamente
     *                              en el contexto de evaluación (por ejemplo, valores calculados previamente,
     *                              constantes externas, flags, etc.).
     * @param parametrosGlobalesNomina Parámetros globales de nómina (UMA, tablas ISR, subsidios, etc.)
     *                                  necesarios para el cálculo.
     * @param evaluator Función que recibe un {@link StandardEvaluationContext} ya construido e
     *                  invoca la lógica de evaluación (por ejemplo, ejecución de SpEL o extracción de variables).
     *
     * @return El resultado de tipo {@code T} generado por la función evaluadora tras aplicar la expresión
     *         en el contexto adecuado.
     *
     * @throws IllegalArgumentException Si la expresión o el contexto son nulos o inválidos.
     * @throws CalcularConceptoException Si ocurre un error durante la evaluación de la expresión,
     *         incluyendo problemas de sintaxis, variables inexistentes o errores de ejecución.
     */
    private <T> T ejecutarEvaluacion(
        String expresion,
        NominaContexto contexto,
        List<ConceptoDTO> lstConceptos,
        Map<String, Object> variablesAdicionales,
        ParametrosGlobalesNomina parametrosGlobalesNomina,
        Function<StandardEvaluationContext, T> evaluator
        ) throws CalcularConceptoException {

            if (expresion == null || expresion.trim().isEmpty()) {
                throw new IllegalArgumentException("La expresión SpEL no puede ser nula o vacía.");
            }
            if (contexto == null) {
                throw new IllegalArgumentException("El contexto de nómina no puede ser nulo.");
            }

            try {
                List<ConceptoDTO> percepcionesDto =
                    (lstConceptos != null) ? lstConceptos : Collections.emptyList();

                StandardEvaluationContext evalContext =
                    crearContexto(contexto, percepcionesDto, parametrosGlobalesNomina);

                if (variablesAdicionales != null && !variablesAdicionales.isEmpty()) {
                    variablesAdicionales.forEach(evalContext::setVariable);
                    LOGGER.debug("Variables adicionales inyectadas: {}", variablesAdicionales.keySet());
                }

                return evaluator.apply(evalContext);

            } catch (Exception ex) {
                String contextoInfo = Optional.ofNullable(contexto)
                        .map(NominaContexto::getPlaza)
                        .map(PlazaEmpleadoPuestoDTO::getNumeroEmpleado)
                        .map(id -> "NumeroEmpleado=" + id)
                        .orElse("ContextoDesconocido");

                String mensaje = String.format(
                        "Error al evaluar la expresión SpEL [%s] para el contexto [%s]. Verifica la sintaxis de la fórmula o las variables disponibles.",
                        expresion, contextoInfo);

                throw new CalcularConceptoException(mensaje, ex);
            }
    }


    /**
     * Crea un contexto de evaluación para la nómina, asignando variables
     * relevantes como percepciones y modelo de plaza.
     *
     * @param contexto       Objeto {@link NominaContexto} que contiene información
     *                       sobre la nómina y los conceptos asociados.
     * @param lstConceptos   Lista de {@link NominaMotorPercepcionDTO} con
     *                       conceptos de todas las percepciones del motor de nómina.
     * @param parametrosGlobalesNomina Conjunto de parámetros globales utilizados por el motor de nómina, tales como UMA,
     *                                 salario mínimo, tablas ISR, factores estatales, etc. No puede ser {@code null}
     *                                 si la regla accede a ellos.
     * @return               {@link StandardEvaluationContext} con variables
     *                       configuradas para la evaluación de reglas.
     */
    private StandardEvaluationContext crearContexto(NominaContexto contexto,List<ConceptoDTO> lstConceptos,ParametrosGlobalesNomina parametrosGlobalesNomina) {
        StandardEvaluationContext evaluationContext = new SpELTraceContext();

        // Obtener lista de ConceptoDTO; si es nula, usar lista vacía
        List<ConceptoDTO> percepcionesList =
            (contexto.getResultadoNomina().getPercepciones() != null)
            ? contexto.getResultadoNomina().getPercepciones()
            : Collections.emptyList();

        // Obtener lista de ConceptoDTO; si es nula, usar lista vacía
        List<ConceptoDTO> deduccionesList =
        (contexto.getResultadoNomina().getDeducciones() != null)
        ? contexto.getResultadoNomina().getDeducciones()
        : Collections.emptyList();

               // Obtener lista de ConceptoDTO; si es nula, usar lista vacía
        List<ConceptoDTO> percepcionesSinPlanList =
               (contexto.getResultadoNomina().getPercepcionesSinPlan() != null)
               ? contexto.getResultadoNomina().getPercepcionesSinPlan()
               : Collections.emptyList();

        // Construir mapa 'codigoEstatal' → sumatoria de 'importe'
        Map<String, BigDecimal> percepcionesMap = HashMap.newHashMap(percepcionesList.size());

        Map<String, BigDecimal> deduccionesMap = HashMap.newHashMap(deduccionesList.size());

        Map<String, BigDecimal> percepcionesMapSinPlan = HashMap.newHashMap(percepcionesSinPlanList.size());

        BigDecimal totalAcumuladoPercepciones = BigDecimal.ZERO;

        BigDecimal totalAcumuladoPercepcionesSinPlan = BigDecimal.ZERO;

        BigDecimal totalAcumuladoDeducciones = BigDecimal.ZERO;

        for (ConceptoDTO c : percepcionesList) {
            String codigo = c.getCodigoEstatal();
            BigDecimal importe = (c.getMonto() != null)
                ? c.getMonto()
                : BigDecimal.ZERO;
            // Si ya existe el código, sumar importe; si no, insertar nuevo
            percepcionesMap.merge(codigo, importe, BigDecimal::add);
            totalAcumuladoPercepciones = totalAcumuladoPercepciones.add(importe);
        }

        for (ConceptoDTO c : deduccionesList) {
            String codigo = c.getCodigoEstatal();
            BigDecimal importe = (c.getMonto() != null)
                ? c.getMonto()
                : BigDecimal.ZERO;
            // Si ya existe el código, sumar importe; si no, insertar nuevo
            deduccionesMap.merge(codigo, importe, BigDecimal::add);
            totalAcumuladoDeducciones = totalAcumuladoDeducciones.add(importe);

        }

        for (ConceptoDTO c : percepcionesSinPlanList) {
            String codigo = c.getCodigoEstatal();
            BigDecimal importe = (c.getMonto() != null)
                ? c.getMonto()
                : BigDecimal.ZERO;
            // Si ya existe el código, sumar importe; si no, insertar nuevo
            percepcionesMapSinPlan.merge(codigo, importe, BigDecimal::add);
            totalAcumuladoPercepcionesSinPlan = totalAcumuladoPercepcionesSinPlan.add(importe);
        }


        // Para cada DTO en lstConceptos, setear P_CONCEP_EST_<codigoEstatal>
        for (ConceptoDTO dto : lstConceptos ) {
            String codigo = dto.getCodigoEstatal();

            // Verifica que el código no sea nulo o vacío
            if (codigo == null || codigo.trim().isEmpty()) {
                continue; // Ignorar este DTO
            }

            // Reemplaza todos los puntos por guiones bajos
            String codigoSaneado = codigo.trim().replace('.', '_');
            if(dto.getTipoConcepto().equals(TipoConcepto.PERCEPCION)){
            
                evaluationContext.setVariable(SpELVariables.P_CONCEP_EST_PREFIX + codigoSaneado,
                    percepcionesMap.getOrDefault(codigo, BigDecimal.ZERO)
                );

                evaluationContext.setVariable(SpELVariables.P_CONCEP_EST_SIN_PLAN_PREFIX + codigoSaneado,
                    percepcionesMapSinPlan.getOrDefault(codigo, BigDecimal.ZERO)
                );

            }else{
                evaluationContext.setVariable(SpELVariables.P_CONCEP_EST_DEDUCCION_PREFIX + codigoSaneado,
                    deduccionesMap.getOrDefault(codigo, BigDecimal.ZERO)
                );

            }
        }


        // Variable P_MODELO con ID de modelo de plaza o 0L si es nulo
        int modeloId = 0;
        String tipoModelo = NominaConstants.VACIO;
        int anioServicio = 0;
        BigDecimal factorIsssteZac = BigDecimal.ZERO;
        if (contexto.getPlaza() != null) {

            if(contexto.getPlaza().getModeloId() != null){
                modeloId = contexto.getPlaza().getModeloId().intValue();
            }
            if(contexto.getPlaza().getTipoModelo() !=null){
                tipoModelo = contexto.getPlaza().getTipoModelo().trim();
            }

            if(contexto.getPlaza().getAnioServicio()!=null ){
                anioServicio = contexto.getPlaza().getAnioServicio();
            }


            if(contexto.getPlaza().getPorcentajeEmpleadoIssstezac() !=null ){
                factorIsssteZac = contexto.getPlaza().getPorcentajeEmpleadoIssstezac();
            }


        }


        evaluationContext.setVariable(SpELVariables.P_TOTAL_PERCEPCIONES_ACUMULADO, totalAcumuladoPercepciones);
        evaluationContext.setVariable(SpELVariables.P_TOTAL_DEDUCCIONES_ACUMULADO, totalAcumuladoDeducciones);
        evaluationContext.setVariable(SpELVariables.P_MODELO, modeloId);
        evaluationContext.setVariable(SpELVariables.P_TIPO_MODELO, tipoModelo);
        evaluationContext.setVariable(SpELVariables.P_ANIO_SERVICIO, anioServicio);
        evaluationContext.setVariable(SpELVariables.P_FACTOR_EMPLEADO_ISSSTEZAC, factorIsssteZac);
        evaluationContext.setVariable(SpELVariables.P_TABLA_ISR_MENSUAL, parametrosGlobalesNomina.getConfigIsrMensual());
        evaluationContext.setVariable(SpELVariables.P_TABLA_ISR_ANUAL, parametrosGlobalesNomina.getConfigIsrAnual());
        evaluationContext.setVariable(SpELVariables.P_VALOR_UMA_DIARIA, parametrosGlobalesNomina.getMontoUma());
        
        // Registrar la función
        registrarFunciones(evaluationContext);

        return evaluationContext;
    }

    /**
     * Registra en el {@link StandardEvaluationContext} todas las funciones personalizadas
     * que estarán disponibles en las expresiones SpEL utilizadas por el motor de nómina.
     *
     * <p>Este método vincula, mediante reflexión, los nombres de función definidos en
     * {@link SpELVariables} con los métodos estáticos correspondientes de la clase
     * {@link SpELFuncionesUtil}. De esta forma, las reglas expresadas en SpEL pueden
     * invocar directamente funciones matemáticas y de cálculo de ISR.</p>
     *
     * <p>Funciones registradas:</p>
     * <ul>
     *   <li>{@code fnDividir} – Divide dos valores con redondeo y escala configurable.</li>
     *   <li>{@code fnDividirSinRedondear} – Divide dos valores sin aplicar redondeo explícito.</li>
     *   <li>{@code fnBrutoDesdeNetoIsr} – Calcula el ingreso bruto necesario para alcanzar un neto deseado considerando ISR.</li>
     *   <li>{@code fnCalcularIsr} – Calcula el ISR a partir de un ingreso bruto y la tabla ISR proporcionada.</li>
     *   <li>{@code fnCalcularPiramidacionQuincenal} – Calcula la piramidación de un concepto para que el neto coincida con el deseado.</li>
     * </ul>
     *
     * <p>Ejemplo de uso en una expresión SpEL:</p>
     * <pre>
     *     #{fnDividir(totalIngresos, numeroPersonas, 2)}
     *     #{fnBrutoDesdeNetoIsr(10000, tablaIsr)}
     *     #{fnCalcularPiramidacionQuincenal(netoDeseado, montoInicial, percepcionesConPlan,
     *                                       isrConPlan, percepcionesSinPlan, isrSinPlan, tablaIsr)}
     * </pre>
     *
     * @param context contexto de evaluación SpEL donde se registrarán las funciones.
     * @throws IllegalStateException si ocurre un error al registrar alguna de las funciones.
     */
    public void registrarFunciones(StandardEvaluationContext context) {
        try {


            context.registerFunction(
                SpELVariables.FN_DIVIDIR,
                SpELFuncionesUtil.class.getDeclaredMethod(
                    SpELVariables.FN_DIVIDIR, BigDecimal.class, BigDecimal.class, int.class)
            );

            context.registerFunction(
                SpELVariables.FN_DIVIDIR_SIN_REDONDEAR,
                SpELFuncionesUtil.class.getDeclaredMethod(
                    SpELVariables.FN_DIVIDIR_SIN_REDONDEAR, BigDecimal.class, BigDecimal.class)
            );

            context.registerFunction(
                SpELVariables.FN_BRUTO_DESDE_NETO_ISR,
                SpELFuncionesUtil.class.getDeclaredMethod(
                    SpELVariables.FN_BRUTO_DESDE_NETO_ISR, BigDecimal.class, List.class)
            );

            context.registerFunction(
                SpELVariables.FN_CALCULAR_ISR,
                SpELFuncionesUtil.class.getDeclaredMethod(
                    SpELVariables.FN_CALCULAR_ISR, BigDecimal.class, List.class)
            );
            
            context.registerFunction(
                SpELVariables.FN_CALCULAR_PIRAMIDACION_QUINCENAL,
                SpELFuncionesUtil.class.getDeclaredMethod(
                    SpELVariables.FN_CALCULAR_PIRAMIDACION_QUINCENAL,
                    BigDecimal.class,
                    BigDecimal.class,
                    BigDecimal.class,
                    BigDecimal.class,
                    BigDecimal.class,
                    BigDecimal.class,
                     List.class)
            );
            
            context.registerFunction(
                SpELVariables.FN_CALCULAR_PIRAMIDACION_PRIMA_VACACIONAL,
                SpELFuncionesUtil.class.getDeclaredMethod(
                    SpELVariables.FN_CALCULAR_PIRAMIDACION_PRIMA_VACACIONAL,
                    BigDecimal.class,
                    BigDecimal.class,
                    BigDecimal.class,
                    BigDecimal.class,
                    BigDecimal.class,
                    BigDecimal.class,
                     List.class)
            );
            

        } catch (NoSuchMethodException | SecurityException e) {
            log.error("Error registrando la función 'dividir'", e);
            throw new IllegalStateException("Fallo al registrar función dividir", e);
        }
    }

}
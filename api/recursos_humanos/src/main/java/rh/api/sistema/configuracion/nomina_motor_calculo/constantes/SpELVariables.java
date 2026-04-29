package rh.api.sistema.configuracion.nomina_motor_calculo.constantes;

import java.math.BigDecimal;

public class SpELVariables {

    // -----------------------------------------------------------------------------------
    // Datos del modelo o tipo de plaza
    // -----------------------------------------------------------------------------------

    /**
     * Nombre de la variable que almacena el ID de modelo de plaza en el contexto
     * SpEL.
     */
    public static final String P_MODELO = "P_MODELO";

    /**
     * Nombre de la variable que almacena el tipo de modelo de plaza en el contexto
     * SpEL.
     */
    public static final String P_TIPO_MODELO = "P_TIPO_MODELO";

    /**
     * Años de servicio del empleado (usado para prima vacacional, etc.).
     */
    public static final String P_ANIO_SERVICIO = "P_ANIO_SERVICIO";

    // -----------------------------------------------------------------------------------
    // Prefijos para percepciones y deducciones por código estatal
    // -----------------------------------------------------------------------------------

    /**
     * Prefijo para las variables de percepciones según el código estatal.
     * Cada variable tendrá la forma: {@code P_CONCEP_EST_<codigoEstatal>}.
     */
    public static final String P_CONCEP_EST_PREFIX = "P_CONCEP_EST_";

    /**
     * Prefijo para percepciones estatales sin plan.
     * Cada variable tendrá la forma: {@code P_CONCEP_EST_SIN_PLAN_<codigoEstatal>}.
     */
    public static final String P_CONCEP_EST_SIN_PLAN_PREFIX = "P_CONCEP_EST_SIN_PLAN_";

    /**
     * Prefijo para las variables de percepciones según el código estatal.
     * Cada variable tendrá la forma: {@code P_CONCEP_EST_<codigoEstatal>}.
     */
    public static final String P_CONCEP_EST_DEDUCCION_PREFIX = "P_CONCEP_EST_DEDUCCION_";

    // -----------------------------------------------------------------------------------
    // Totales acumulados
    // -----------------------------------------------------------------------------------

    /**
     * Total acumulado de percepciones gravables (plan).
     */
    public static final String P_TOTAL_PERCEPCIONES_ACUMULADO = "P_TOTAL_PERCEPCIONES_ACUMULADO";

    /**
     * Total acumulado de deducciones (plan).
     **/
    public static final String P_TOTAL_DEDUCCIONES_ACUMULADO = "P_TOTAL_DEDUCCIONES_ACUMULADO";

    // -----------------------------------------------------------------------------------
    // Factores y porcentajes
    // -----------------------------------------------------------------------------------
    public static final String P_FACTOR_EMPLEADO_ISSSTEZAC = "P_FACTOR_EMPLEADO_ISSSTEZAC";

    // -----------------------------------------------------------------------------------
    // Variables habilitadas despues del calculo del ISR
    // -----------------------------------------------------------------------------------
    /**
     * Total de percepciones por tabulador **con plan** aplicable al empleado.
     */
    public static final String P_TABULARES_PLAN = "P_TABULARES_PLAN";
    /**
     * Total de percepciones por tabulador **sin plan** aplicable al empleado.
     */
    public static final String P_TABULARES_SIN_PLAN = "P_TABULARES_SIN_PLAN";
    /**
     * Monto de ISR calculado **con plan** (ISR correspondiente al salario con
     * plan).
     */
    public static final String P_ISR_PLAN = "P_ISR_PLAN";

    /**
     * Total de percepciones sujetas a retención ISSSTEZAC (aplica para cuotas
     * ISSSTEZAC).
     */
    public static final String P_TOTAL_PERCEPCIONES_ISSSTEZAC = "P_TOTAL_PERCEPCIONES_ISSSTEZAC";
    /**
     * Total de percepciones **gravables con plan** utilizadas en el cálculo de
     * deducciones (ISR, cuotas, etc.).
     */
    public static final String P_TOTAL_PERCEPCIONES_GRAVABLES = "P_TOTAL_PERCEPCIONES_GRAVABLES";

    /**
     * Total de percepciones **gravables sin plan** utilizadas en el cálculo de
     * deducciones (ISR, cuotas, etc.).
     */
    public static final String P_TOTAL_PERCEPCIONES_GRAVABLES_SIN_PLAN = "P_TOTAL_PERCEPCIONES_GRAVABLES_SIN_PLAN";


    /**
     * Nombre de la variable que representa la tabla de ISR mensual.
     */
    public static final String P_TABLA_ISR_MENSUAL = "P_TABLA_ISR_MENSUAL";

    /**
     * Nombre de la variable que representa la tabla de ISR anual.
     */
    public static final String P_TABLA_ISR_ANUAL = "P_TABLA_ISR_ANUAL";

    /**
     * Valor actual de la UMA (Unidad de Medida y Actualización) en su modalidad diaria.
     *
     * <p>Esta variable se inyecta en el contexto SpEL para permitir que las reglas
     * de cálculo de conceptos accedan directamente al valor vigente de la UMA diaria,
     * el cual puede ser utilizado en operaciones relacionadas con límites legales,
     * topes de percepciones, o determinación de prestaciones.</p>
     *
     * <p>Ejemplo de uso en una expresión SpEL:</p>
     * <pre>
     *     #{#P_VALOR_UMA_DIARIA * 30}   // cálculo del valor mensual aproximado
     * </pre>
     *
     * <p>El valor es proporcionado por los parámetros globales de nómina y
     * corresponde al importe diario definido por el INEGI para el ejercicio fiscal actual.</p>
     */
    public static final String P_VALOR_UMA_DIARIA = "P_VALOR_UMA_DIARIA";

    /**
     * Nombre de la variable disponible en el contexto SpEL que representa 
     * el monto evaluado del concepto actualmente en cálculo dentro del motor de nómina.
     *
     * <p>Esta variable se utiliza durante la ejecución de reglas para referirse 
     * al valor numérico del concepto que está siendo procesado en ese momento, 
     * permitiendo realizar operaciones adicionales (por ejemplo: piramidación, 
     * ajustes, deducciones o validaciones de montos).</p>
     *
     * <p>Ejemplo de uso en una expresión SpEL:</p>
     * <pre>
     *     #{#P_MONTO_CONCEPTO * 0.10}
     * </pre>
     *
     * El ejemplo anterior calcula el 10% del monto del concepto en evaluación.
     */
    public static final String P_MONTO_CONCEPTO = "P_MONTO_CONCEPTO";

      /**
     * Valor de salida que representa el monto definitivo de ISR calculado en la expresión SpEL.
     *
     * <p>Esta variable refleja el resultado final del cálculo de ISR después de aplicar
     * las reglas correspondientes (plan, sin plan, subsidios, etc.), y se considera
     * como el ISR que impacta en la nómina del empleado.</p>
     *
     * <p>Ejemplo de uso en una expresión SpEL:</p>
     * <pre>
     *     #R_ISR = fnCalcularIsr(#P_TOTAL_PERCEPCIONES_GRAVABLES, #P_TABLA_ISR_MENSUAL)
     * </pre>
     */
    public static final String R_ISR = "R_ISR";

    /**
     * Valor de salida que representa el monto definitivo del concepto en cálculo.
     *
     * <p>Esta variable almacena el valor final del concepto después de aplicar reglas
     * de ISR, piramidación, redondeos o cualquier otro ajuste definido en el motor de nómina.</p>
     *
     * <p>Ejemplo de uso en una expresión SpEL:</p>
     * <pre>
     *     #R_MONTO_CONCEPTO = #P_MONTO_CONCEPTO - #R_ISR
     * </pre>
     */
    public static final String R_MONTO_CONCEPTO = "R_MONTO_CONCEPTO";

    /**
     * Valor especial que contiene el último valor evaluado dentro del script SpEL.
     *
     * <p>Se utiliza como referencia de depuración o para extraer el resultado de la
     * última línea ejecutada en un bloque de reglas. Este valor puede coincidir con
     * {@link #R_ISR} o {@link #R_MONTO_CONCEPTO}, dependiendo de la lógica definida,
     * o bien representar un cálculo intermedio final.</p>
     *
     * <p>Ejemplo de uso en un script SpEL:</p>
     * <pre>
     *     #R_ISR = fnCalcularIsr(...)
     *     #R_MONTO_CONCEPTO = #P_MONTO_CONCEPTO - #R_ISR
     *     // En este caso, #R_LAST_VALUE contendrá el mismo valor que #R_MONTO_CONCEPTO
     * </pre>
     */
    public static final String R_LAST_VALUE = "R_LAST_VALUE";
    /**
     * Nombre de la función SpEL que representa una división segura entre dos {@link BigDecimal},
     * utilizada en expresiones del motor para evitar divisiones por cero.
     * La firma esperada de esta función es: {@code BigDecimal fnDividir(BigDecimal dividendo, BigDecimal divisor)}.
     */
    public static final String FN_DIVIDIR = "fnDividir";

    /**
     * Nombre de la función SpEL para realizar divisiones sin aplicar redondeo explícito.
     *
     * <p>Se utiliza en las expresiones del motor de reglas para invocar el método
     * correspondiente en utilerías matemáticas. La función expone la operación 
     * de división básica en {@link java.math.BigDecimal}, devolviendo el cociente 
     * tal cual lo entrega la API de Java.</p>
     *
     * <p>Ejemplo de uso en una expresión SpEL:</p>
     * <pre>
     *     #{#FN_DIVIDIR_SIN_REDONDEAR(ingreso, personas)}
     * </pre>
     */
    public static final String FN_DIVIDIR_SIN_REDONDEAR = "fnDividirSinRedondear";

    /**
     * Nombre de la función SpEL que permite calcular el ISR dado un ingreso y una tabla de tramos ISR.
     * La firma esperada de esta función es:
     * {@code BigDecimal fnCalcularIsr(BigDecimal ingreso, List<NominaMotorConfigIsrDTO> tablaIsr)}.
     * Esta función encapsula la lógica de búsqueda del tramo correspondiente y el cálculo del impuesto aplicable.
     */
    public static final String FN_CALCULAR_ISR = "fnCalcularIsr";
    
    /**
     * Nombre de la función SpEL registrada como {@code fnBrutoDesdeNetoIsr}, la cual permite estimar el ingreso bruto
     * requerido para alcanzar un ingreso neto deseado, considerando una tabla ISR determinada.
     *
     * <p>Esta función es útil en cálculos de nómina cuando se necesita invertir el proceso de cálculo del ISR,
     * es decir, dado un ingreso neto objetivo y una tabla ISR, estimar cuál debe ser el ingreso bruto para que,
     * después de aplicar la retención de ISR, se obtenga el neto deseado.</p>
     *
     * <p>La firma esperada de la función es la siguiente:</p>
     * <pre>{@code
     * fnBrutoDesdeNetoIsr(netoDeseado: BigDecimal, tablaIsr: List<NominaMotorConfigIsrDTO>): BigDecimal
     * }</pre>
     *
     * <p>Ejemplo de uso en una regla SpEL:</p>
     * <pre>{@code
     * #vars['INGRESO_BRUTO'] = fnBrutoDesdeNetoIsr(#netoDeseado, #tablaIsr)
     * }</pre>
     *
     * @see NominaMotorCalculoUtils#calcularIngresoBrutoDesdeNeto(java.math.BigDecimal, java.util.List)
     */
    public static final String FN_BRUTO_DESDE_NETO_ISR = "fnBrutoDesdeNetoIsr";
    
    /**
     * Nombre de la función SpEL que expone la operación de piramidación quincenal de ISR. 
     *
     * <p>Se utiliza dentro de las expresiones del motor de reglas para invocar la lógica de 
     * cálculo que ajusta el monto bruto de un concepto, de modo que el neto final recibido 
     * coincida con el neto deseado. Internamente, esta función delega al servicio 
     * {@code NominaMotorIsrCalculatorService#calcularPiramidacionQuincenalFn}.</p>
     *
     * <p>Ejemplo de uso en una expresión SpEL:</p>
     * <pre>
     *     #{fnCalcularPiramidacionQuincenal(netoDeseado, montoInicialConcepto, 
     *         percepcionesConPlan, isrConPlan, percepcionesSinPlan, isrSinPlan, tablaIsr)}
     * </pre>
     */
    public static final String FN_CALCULAR_PIRAMIDACION_QUINCENAL = "fnCalcularPiramidacionQuincenal";

    /**
   * Nombre de la función SpEL que expone la operación de piramidación para la prima vacacional.
   *
   * <p>Esta función está diseñada para ser utilizada dentro de expresiones SpEL del motor de reglas,
   * permitiendo calcular el monto bruto requerido de la prima vacacional de forma que el trabajador
   * reciba un neto constante, absorbiendo así su propio ISR.</p>
   *
   * <p>Internamente, esta función delega al servicio
   * {@code NominaMotorIsrCalculatorService#calcularPiramidacionPrimaVacacionalFn}.</p>
   *
   * <p>Ejemplo de uso en una expresión SpEL:</p>
   * <pre>
   *     #{fnCalcularPiramidacionPrimaVacacional(ingresoGravadoBaseMensual, importeBrutoInicial,
   *         importeExento, dias, factorMensualizacion, isrBaseMensual, tablaIsr)}
   * </pre>
   */
    public static final String FN_CALCULAR_PIRAMIDACION_PRIMA_VACACIONAL = "fnCalcularPiramidacionPrimaVacacional";


    private SpELVariables() {
    } // evitar instanciación
}

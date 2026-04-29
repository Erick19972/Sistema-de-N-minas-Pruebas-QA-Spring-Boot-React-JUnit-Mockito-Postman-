package rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import rh.api.sistema.configuracion.nomina_motor_calculo.config.SpringContext;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorConfigIsrDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorIsrCalculatorService;

/**
 * Utilidades estáticas para ser utilizadas dentro de expresiones SpEL
 * en el contexto del motor de cálculo de nómina.
 *
 * <p>
 * Esta clase contiene funciones auxiliares que pueden ser registradas en
 * el {@link org.springframework.expression.spel.support.StandardEvaluationContext}
 * y posteriormente invocadas desde reglas SpEL para operaciones matemáticas seguras,
 * como divisiones que evitan errores por división entre cero.
 * </p>
 */
public class SpELFuncionesUtil {

    /**
     * Realiza una división segura entre dos valores {@link BigDecimal}, evitando errores por división entre cero.
     *
     * <p>Si el divisor es {@code null} o cero, se retorna {@link BigDecimal#ZERO} como resultado.</p>
     *
     * <p>La operación utiliza la escala y el modo de redondeo {@link RoundingMode#HALF_UP}.</p>
     *
     * @param dividendo El valor numerador de la operación. Puede ser {@code null}, en cuyo caso se considera {@code BigDecimal.ZERO}.
     * @param divisor El valor denominador. Si es {@code null} o igual a cero, se retorna {@code BigDecimal.ZERO}.
     * @param escala Número de decimales que debe conservar el resultado.
     * @return Resultado de la división con la escala especificada y redondeo {@code HALF_UP},
     *         o {@code BigDecimal.ZERO} si el divisor es inválido.
     */
    public static BigDecimal fnDividir(BigDecimal dividendo, BigDecimal divisor, int escala) {
        if (divisor == null || BigDecimal.ZERO.compareTo(divisor) == 0) {
            return BigDecimal.ZERO; // o lanza excepción si prefieres
        }
        return dividendo.divide(divisor, escala, RoundingMode.HALF_UP);
    }


    /**
     * Divide de forma segura un dividendo entre un divisor.
     *
     * <p>Si el divisor es {@code null} o igual a cero, el método devuelve 
     * {@link BigDecimal#ZERO} en lugar de lanzar una excepción, lo cual lo hace 
     * más seguro para expresiones en SpEL u otros cálculos dinámicos.</p>
     *
     * <p>Ejemplos:</p>
     * <pre>
     *     fnDividir(new BigDecimal("10"), new BigDecimal("2"));   // retorna 5
     *     fnDividir(new BigDecimal("10"), BigDecimal.ZERO);       // retorna 0
     *     fnDividir(new BigDecimal("10"), null);                  // retorna 0
     * </pre>
     *
     * @param dividendo valor que se desea dividir.
     * @param divisor   valor por el cual se divide el dividendo.
     * @return el cociente de la división si el divisor es válido; en caso contrario, {@link BigDecimal#ZERO}.
     */
    public static BigDecimal fnDividirSinRedondear(BigDecimal dividendo, BigDecimal divisor) {
        if (divisor == null || BigDecimal.ZERO.compareTo(divisor) == 0) {
            return BigDecimal.ZERO; // o lanza excepción si prefieres
        }
        return dividendo.divide(divisor,NominaConstants.DECIMALES_MAXIMO_DIVISION_SIN_REDONDEAR,NominaConstants.REDONDEO_CALCULO_ISR);
    }


    /**
     * Función SpEL que calcula el ingreso bruto necesario para alcanzar un ingreso neto deseado,
     * utilizando una tabla ISR proporcionada.
     *
     * @param netoDeseado ingreso neto deseado
     * @param tablaIsr tabla de tramos ISR aplicable
     * @return ingreso bruto estimado
     */
    public static BigDecimal fnBrutoDesdeNetoIsr(BigDecimal netoDeseado, List<NominaMotorConfigIsrDTO> tablaIsr) {
        return SpringContext.getBean(NominaMotorIsrCalculatorService.class)
                            .calcularBrutoDesdeNeto(netoDeseado, tablaIsr);
    }

    /**
     * Función SpEL que calcula el ISR a partir de un ingreso bruto y una tabla ISR proporcionada.
     *
     * @param ingreso ingreso bruto a evaluar
     * @param tablaIsr tabla de tramos ISR aplicable
     * @return ISR calculado
     */
    public static BigDecimal fnCalcularIsr(BigDecimal ingreso, List<NominaMotorConfigIsrDTO> tablaIsr) {
        return SpringContext.getBean(NominaMotorIsrCalculatorService.class)
                            .calcularIsrParaIngresoFn(ingreso, tablaIsr);
    }

    /**
     * Función SpEL que calcula la piramidación de ISR para un concepto específico, 
     * a fin de alcanzar un neto deseado. 
     *
     * <p>Esta función delega el cálculo a {@link NominaMotorIsrCalculatorService#calcularPiramidacionQuincenalFn},
     * que implementa la lógica de piramidación mediante búsqueda binaria.</p>
     *
     * <p>La piramidación es necesaria cuando la adición de un concepto modifica el ISR 
     * retenido, lo que impacta el neto recibido. Este método ajusta el monto bruto del 
     * concepto para que el neto final coincida con el esperado.</p>
     *
     * <p>Ejemplo de uso en una expresión SpEL:</p>
     * <pre>
     *     #{fnCalcularIsr(netoDeseado, montoInicialConcepto, percepcionesConPlan, 
     *                     isrConPlan, percepcionesSinPlan, isrSinPlan, tablaIsr)}
     * </pre>
     *
     * @param netoDeseado          Monto neto que se busca alcanzar.
     * @param montoInicialConcepto Monto inicial del concepto a piramidar (puede ser {@code null}).
     * @param percepcionesConPlan  Percepciones gravables quincenales con plan.
     * @param isrConPlan           ISR quincenal calculado con plan.
     * @param percepcionesSinPlan  Percepciones gravables quincenales sin plan.
     * @param isrSinPlan           ISR quincenal calculado sin plan.
     * @param tablaIsr             Tabla ISR aplicable (definida en términos mensuales).
     * @return El monto bruto calculado para el concepto, ajustado mediante piramidación 
     *         para que el neto final corresponda al {@code netoDeseado}.
     */
    public static BigDecimal fnCalcularPiramidacionQuincenal(
            BigDecimal netoDeseado,
            BigDecimal montoInicialConcepto,
            BigDecimal percepcionesConPlan,
            BigDecimal isrConPlan,
            BigDecimal percepcionesSinPlan,
            BigDecimal isrSinPlan,
            List<NominaMotorConfigIsrDTO> tablaIsr
    ) {
        return SpringContext.getBean(NominaMotorIsrCalculatorService.class)
                            .calcularPiramidacionQuincenalFn(netoDeseado, montoInicialConcepto, percepcionesConPlan,
                            isrConPlan, percepcionesSinPlan, isrSinPlan, tablaIsr);
    }
    
    /**
     * Función SpEL que calcula la piramidación de la prima vacacional,
     * <p>Internamente, se obtiene el bean {@link NominaMotorIsrCalculatorService}
     * desde el contexto de Spring y se delega la llamada a
     * {@code calcularPiramidacionPrimaVacacionalFn}.</p>
     *
     * @param ingresoGravadoBaseMensual Ingreso gravado mensual sin incluir la prima vacacional.
     * @param importeBrutoInicial       Importe bruto inicial de la prima vacacional (sin ISR piramidado).
     * @param importeExento             Importe exento de la percepción conforme a la legislación fiscal.
     * @param diasPrestacionConcepto    Número de días aplicables al concepto (ej. días de vacaciones).
     * @param factorMensualizacion      Factor aplicable para mensualizar la percepción.
     * @param isrBaseMensual           ISR mensual determinado antes de incluir la percepción piramidable.
     * @param tablaIsr                  Tabla ISR aplicable (límites, tasas y cuotas fijas).
     * @return El monto resultante de ISR a piramidar para que la percepción absorba su propio impuesto.
     */
    public static BigDecimal fnCalcularPiramidacionPrimaVacacional(
        BigDecimal ingresoGravadoBaseMensual,
        BigDecimal importeBrutoInicial,
        BigDecimal importeExento,
        BigDecimal diasPrestacionConcepto,
        BigDecimal factorMensualizacion,
        BigDecimal isrBaseMensual,
        List<NominaMotorConfigIsrDTO> tablaIsr
    ) {
        return SpringContext.getBean(NominaMotorIsrCalculatorService.class)
                            . calcularPiramidacionIterativa(ingresoGravadoBaseMensual, importeBrutoInicial, importeExento,
                            diasPrestacionConcepto, factorMensualizacion, isrBaseMensual, tablaIsr);
    }



}
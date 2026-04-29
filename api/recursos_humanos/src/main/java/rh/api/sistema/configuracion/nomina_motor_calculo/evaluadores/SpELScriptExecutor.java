package rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores;

import org.springframework.expression.spel.support.StandardEvaluationContext;

import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.SpELVariables;

import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;

import java.math.BigDecimal;
import java.util.*;
@Slf4j
public class SpELScriptExecutor {

    private SpELScriptExecutor(){}

    /**
     * Evalúa una expresión SpEL (Spring Expression Language) dentro de un contexto de evaluación
     * proporcionado y devuelve el resultado como un {@link BigDecimal}.
     *
     * Este método actúa como una interfaz simplificada para ejecutar scripts SpEL que generan
     * resultados numéricos, típicamente utilizados en cálculos de nómina, fórmulas aritméticas
     * u operaciones basadas en reglas dinámicas.
     *
     * @param parser Instancia de {@link ExpressionParser} (por ejemplo, {@code new SpelExpressionParser()})
     *               utilizada para analizar y compilar la expresión.
     * @param context Contexto de evaluación {@link StandardEvaluationContext} que contiene las variables,
     *                funciones y objetos disponibles para el script.
     * @param script La expresión o script SpEL a evaluar. Debe devolver un valor numérico compatible con {@link BigDecimal}.
     *
     * @return El resultado de la evaluación del script como {@link BigDecimal}.
     *
     * @throws RuntimeException si la evaluación de la expresión falla por errores de sintaxis,
     *         tipo de retorno no numérico, o si el contexto no contiene las variables necesarias.
     */
    public static BigDecimal evaluateScript(
            ExpressionParser parser,
            StandardEvaluationContext context,
            String script
    ) {
        return internalEvaluate(parser, context, script);
    }

    /**
     * Evalúa una expresión o script en lenguaje SpEL (Spring Expression Language)
     * dentro de un contexto dado y devuelve un mapa que contiene el último valor
     * evaluado junto con las variables solicitadas.
     *
     * Este método permite, en una sola operación:
     * <ul>
     *     <li>Evaluar un script SpEL y obtener su resultado final como {@code R_LAST_VALUE}.</li>
     *     <li>Extraer valores de variables específicas del contexto tras la evaluación.</li>
     * </ul>
     *
     * Es útil para escenarios de cálculo dinámico de nómina donde se requiere tanto
     * el resultado de la fórmula como el estado de ciertas variables después de la ejecución.
     *
     * @param parser Instancia de {@link ExpressionParser} (por ejemplo {@code new SpelExpressionParser()})
     *               utilizada para analizar y compilar la expresión SpEL.
     * @param context Contexto de evaluación {@link StandardEvaluationContext} que contiene las variables,
     *                funciones y objetos disponibles para el script.
     * @param script La expresión o script SpEL a evaluar. Puede incluir operaciones matemáticas,
     *               condicionales, invocación de funciones y referencias a variables del contexto.
     * @param varsToRetrieve Lista de nombres de variables que se desea recuperar del contexto
     *                       después de ejecutar la expresión. Cada variable será buscada en el
     *                       contexto usando {@link StandardEvaluationContext#lookupVariable(String)}.
     *
     * @return Un {@link Map} que contiene:
     *         <ul>
     *             <li>{@code R_LAST_VALUE}: El resultado final de la evaluación del script (tipo {@link BigDecimal}).</li>
     *             <li>Entradas adicionales: Cada variable solicitada como clave con su valor actual en el contexto.</li>
     *         </ul>
     *
     * @throws RuntimeException Si ocurre un error al evaluar la expresión SpEL internamente.
     *                          (el método interno {@code internalEvaluate} puede lanzar excepciones).
     */
    public static Map<String, Object> evaluateScriptAndReturnVars(
            ExpressionParser parser,
            StandardEvaluationContext context,
            String script,
            List<String> varsToRetrieve
    ) {
        BigDecimal lastValue = internalEvaluate(parser, context, script);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put(SpELVariables.R_LAST_VALUE, lastValue); // opcional: conservar el último valor
        
        for (String var : varsToRetrieve) {
            result.put(var, context.lookupVariable(var));
        }
        return result;
    }

    // --------------------------------------------------------
    // Interno
    // --------------------------------------------------------

    /**
     * Evalúa internamente una expresión SpEL (Spring Expression Language) utilizando el parser
     * y contexto proporcionados, y convierte el resultado a un {@link BigDecimal}.
     *
     * Este método encapsula la lógica base de evaluación de expresiones y se asume que la
     * expresión retorna un resultado numérico. Si el resultado no es un {@link BigDecimal},
     * se intentará realizar una conversión apropiada desde {@code Number} u otros tipos válidos.
     *
     * @param parser Instancia de {@link ExpressionParser} utilizada para analizar y compilar
     *               la expresión proporcionada.
     * @param context Contexto de evaluación {@link StandardEvaluationContext} con las variables,
     *                funciones y objetos accesibles durante la ejecución del script.
     * @param script Cadena de texto que representa la expresión SpEL a evaluar.
     *
     * @return El resultado de la evaluación convertido a {@link BigDecimal}.
     *
     * @throws RuntimeException si ocurre un error durante la evaluación de la expresión,
     *         o si el valor resultante no puede convertirse a {@link BigDecimal}.
     */
    private static BigDecimal internalEvaluate(ExpressionParser parser,StandardEvaluationContext context,String script) {
        List<String> lines = Arrays.asList(script.split("\\r?\\n"));
        BigDecimal lastValue = BigDecimal.ZERO;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("//") || line.startsWith("#LOG")) {
                continue;
            }

            if (SpELTrace.isEnabled()) SpELTrace.log("\nLínea[" + i + "]", line);

            if (line.toUpperCase().startsWith("IF") && line.contains("{")) {
                int endIf = findClosingBrace(lines, i);
                String ifBlock = String.join(" ", lines.subList(i, endIf + 1));
                i = endIf;
                String spel = IfToSpELParser.translateToSpEL(ifBlock);
                if (SpELTrace.isEnabled()) SpELTrace.log("Traducido IF->SpEL", spel);
                lastValue = evaluateLine(parser,context, spel);
            } else {
                lastValue = evaluateLine(parser,context,line);
            }
        }
        return lastValue;
    }
    /**
     * Evalúa una única línea de expresión SpEL (Spring Expression Language) en el contexto
     * proporcionado y devuelve su resultado como un {@link BigDecimal}.
     *
     * Este método es responsable de convertir de forma segura el resultado de la evaluación
     * a un valor numérico, manejando los casos donde el resultado puede ser un número genérico
     * o nulo.
     *
     * <p>Reglas de conversión:
     * <ul>
     *   <li>Si el resultado es {@code null}, se retorna {@code BigDecimal.ZERO}.</li>
     *   <li>Si el resultado es una instancia de {@code BigDecimal}, se retorna directamente.</li>
     *   <li>Si el resultado es una instancia de {@code Number}, se convierte usando {@code BigDecimal.valueOf}.</li>
     *   <li>Si el resultado no es numérico, se lanza una excepción.</li>
     * </ul>
     *
     * @param parser Instancia de {@link ExpressionParser} usada para compilar la expresión.
     * @param context Contexto de evaluación {@link StandardEvaluationContext} que contiene
     *                las variables, funciones y objetos necesarios para la evaluación.
     * @param line Línea de expresión SpEL a evaluar. Debe ser una expresión válida que retorne
     *             un valor numérico o convertible a {@link BigDecimal}.
     *
     * @return El valor evaluado como {@link BigDecimal}, o {@code BigDecimal.ZERO} si el resultado es nulo.
     *
     * @throws IllegalArgumentException Si el resultado no puede convertirse a {@link BigDecimal},
     *         o si la expresión no produce un valor numérico válido.
     */
    private static BigDecimal evaluateLine(ExpressionParser parser,StandardEvaluationContext context,String line) {
        try {
            if (SpELTrace.isEnabled()) {
                String replaced = SpELTrace.substituteVariables(context, line);
                SpELTrace.log("Expresión con valores", replaced);
            }
            Expression expression = parser.parseExpression(line);
            Object value = expression.getValue(context);
            if (SpELTrace.isEnabled()) SpELTrace.log("Resultado evaluación", value);
            if (value == null) {
                return BigDecimal.ZERO;
            }
            if (value instanceof BigDecimal) {
                return (BigDecimal) value;
            }
            if (value instanceof Number) {
                return new BigDecimal(value.toString());
            }
            throw new IllegalArgumentException("La expresión no retornó un número: " + line);
        } catch (Exception e) {
            if (SpELTrace.isEnabled()) SpELTrace.log("Error en expresión", e.getMessage());
            throw e;
        }
    }

    /**
     * Busca la línea que contiene la llave de cierre correspondiente (`}`) para un bloque que
     * inicia con una llave de apertura (`{`) a partir de una posición determinada.
     *
     * Este método es útil para identificar la delimitación de bloques como `if { ... }` en scripts
     * multibloque, especialmente en estructuras tipo DSL o scripts SpEL personalizados.
     *
     * <p>La búsqueda considera múltiples llaves anidadas correctamente, y realiza el seguimiento
     * del balance entre llaves de apertura y cierre.
     *
     * @param lines Lista de líneas de texto que representan un script o conjunto de instrucciones.
     * @param start Índice desde el cual se inicia la búsqueda del bloque. Se asume que en esta o
     *              en una línea posterior existe al menos una llave de apertura (`{`).
     *
     * @return El índice (posición en la lista) de la línea que contiene la llave de cierre (`}`)
     *         correspondiente al bloque iniciado en {@code start}.
     *
     * @throws RuntimeException Si no se encuentra una llave de cierre correspondiente,
     *         es decir, si el balance de llaves nunca llega a cero.
     */
    private static int findClosingBrace(List<String> lines, int start) {
        int braces = 0;
        for (int i = start; i < lines.size(); i++) {
            String line = lines.get(i);
            for (char c : line.toCharArray()) {
                if (c == '{')
                    braces++;
                if (c == '}')
                    braces--;
            }
            if (braces == 0)
                return i;
        }
        throw new RuntimeException("No se encontró llave de cierre para el bloque IF.");
    }


}

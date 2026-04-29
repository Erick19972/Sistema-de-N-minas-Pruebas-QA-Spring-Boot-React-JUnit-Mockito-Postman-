package rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
* Clase utilitaria para detectar y transformar una regla con IF / ELSE IF / ELSE
* a una expresión SpEL que utiliza operadores ternarios anidados.
* 
* <p>
* Si la regla de entrada no contiene ningún bloque IF válido, retorna el texto
* original sin realizar ninguna transformación.
* </p>
*/
public class IfToSpELParser {

    /**
     * Constructor privado para evitar instanciación.
     */
    private IfToSpELParser() {

    }

    /**
     * Patrón principal que detecta bloques IF, ELSE IF y ELSE en la regla de entrada.
     * <ul>
     *   <li>
     *     Para <b>IF</b> y <b>ELSE IF</b>, captura:
     *     <ul>
     *       <li>Grupo 1: la palabra clave ("IF" o "ELSE IF").</li>
     *       <li>Grupo 2: la condición dentro de paréntesis.</li>
     *       <li>Grupo 3: la expresión dentro de llaves.</li>
     *     </ul>
     *   </li>
     *   <li>
     *     Para <b>ELSE</b>, captura:
     *     <ul>
     *       <li>Grupo 4: la palabra clave "ELSE".</li>
     *       <li>Grupo 5: la expresión dentro de llaves (sin condición).</li>
     *     </ul>
     *   </li>
     * </ul>
     */
    private static final Pattern BLOCK_PATTERN = Pattern.compile(
            "(IF|ELSE IF)\\s*\\(([^)]*)\\)\\s*\\{([^}]*)\\}" + // IF ó ELSE IF: condición y bloque
                    "|(ELSE)\\s*\\{([^}]*)\\}", // ELSE: bloque sin condición
            Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);

/**
     * Traduce un texto que contiene una regla estilo IF / ELSE IF / ELSE
     * a una única expresión SpEL basada en operadores ternarios anidados.
     * 
     * <p>
     * El texto de entrada debe respetar este patrón básico:
     * <pre>
     * IF (&lt;condición1&gt;) {
     *     &lt;expresión1&gt;
     * } ELSE IF (&lt;condición2&gt;) {
     *     &lt;expresión2&gt;
     * } ELSE {
     *     &lt;expresiónPorDefecto&gt;
     * }
     * </pre>
     * Donde las condiciones usan operadores lógicos estándar (||, &&, ==, etc.)
     * y las expresiones pueden contener paréntesis y operadores aritméticos.
     * </p>
     * 
     * <p>
     * Si no se encuentra ningún bloque IF válido, este método devuelve el
     * texto original sin modificaciones.
     * </p>
     *
     * @param ruleText cadena de texto que contiene la regla a transformar.
     * @return la cadena resultante en sintaxis SpEL (operadores ternarios anidados),
     *         o bien el texto original si no hay ningún bloque IF válido.
     * @throws IllegalArgumentException si {@code ruleText} es {@code null}.
     */
    public static String translateToSpEL(String ruleText) {
        if (ruleText == null) {
            throw new IllegalArgumentException("La regla no puede ser nula.");
        }

        // Verificar si existe al menos un bloque IF/ELSE IF/ELSE; si no, regresar
        // original
        Matcher detectMatcher = BLOCK_PATTERN.matcher(ruleText);
        if (!detectMatcher.find()) {
            // No se encontró ningún bloque IF válido
            return ruleText;
        }

        // Volver a crear el matcher para extraer todos los bloques desde el inicio
        Matcher matcher = BLOCK_PATTERN.matcher(ruleText);
        List<Branch> branches = new ArrayList<>();

        while (matcher.find()) {
            if (matcher.group(1) != null) {
                // IF o ELSE IF
                String keyword = matcher.group(1).toUpperCase();
                String condition = matcher.group(2).trim();
                String expression = matcher.group(3).trim();
                branches.add(new Branch(keyword, condition, expression));
            } else if (matcher.group(4) != null) {
                // ELSE sin condición
                String expression = matcher.group(5).trim();
                branches.add(new Branch("ELSE", null, expression));
            }
        }

        if (branches.isEmpty() || !branches.get(0).keyword.equals("IF")) {
            // Aunque detectó algo, no inicia con IF válido; devolvemos original
            return ruleText;
        }

        // Construir la expresión SpEL usando operadores ternarios anidados
        return buildTernaryExpression(branches);
    }

    /**
     * Construye la expresión ternaria anidada a partir de la lista de ramas.
     *
     * @param branches lista de objetos {@link Branch} en el orden en que aparecen:
     *                 <ol>
     *                   <li>IF</li>
     *                   <li>posibles ELSE IF(s)</li>
     *                   <li>opcional ELSE</li>
     *                 </ol>
     * @return cadena completa en sintaxis SpEL con paréntesis adecuados.
     */
    private static String buildTernaryExpression(List<Branch> branches) {
        StringBuilder sb = new StringBuilder();
        sb.append(buildNested(branches, 0));
        return sb.toString();
    }

    /**
     * Genera recursivamente la expresión ternaria anidada para la rama en la posición
     * {@code index} y las subsecuentes.
     *
     * @param branches lista de ramas detectadas.
     * @param index    índice actual dentro de la lista {@code branches}.
     * @return fragmento de expresión SpEL (ya con paréntesis) que representa esta rama
     *         y todas las posteriores.
     */
    private static String buildNested(List<Branch> branches, int index) {
        Branch current = branches.get(index);
        if ("ELSE".equals(current.keyword)) {
            return "(" + sanitizeExpression(current.expression) + ")";
        }

        String cond = sanitizeCondition(current.condition);
        String expr = sanitizeExpression(current.expression);

        if (index + 1 < branches.size()) {
            String nextNested = buildNested(branches, index + 1);
            return "(" + cond + ") ? (" + expr + ") : (" + nextNested + ")";
        } else {
            return "(" + cond + ") ? (" + expr + ") : (0)";
        }
    }

    /**
     * Normaliza la condición eliminando saltos de línea y múltiples espacios
     * consecutivos, dejando un único espacio entre tokens.
     *
     * @param rawCond cadena de condición original (p. ej., "#P_MODELO == 1 || #P_MODELO == 3").
     * @return cadena compacta y sin espacios extras (p. ej., "#P_MODELO == 1 || #P_MODELO == 3").
     */
    private static String sanitizeCondition(String rawCond) {
        return rawCond.replaceAll("\\s+", " ").trim();
    }

    /**
     * Normaliza la expresión eliminando saltos de línea y múltiples espacios
     * consecutivos, dejando un único espacio entre tokens.
     *
     * @param rawExpr cadena de expresión original (p. ej., "#P_CONCEP_EST_23_0  * (2 + 12) / 14").
     * @return cadena compacta y sin espacios extras (p. ej., "#P_CONCEP_EST_23_0 * (2 + 12) / 14").
     */
    private static String sanitizeExpression(String rawExpr) {
        return rawExpr.replaceAll("\\s+", " ").trim();
    }

    /**
     * Clase auxiliar que representa cada bloque (IF, ELSE IF o ELSE) detectado
     * en la regla de entrada.  
     * Contiene:
     * <ul>
     *   <li>{@code keyword}: "IF", "ELSE IF" o "ELSE"</li>
     *   <li>{@code condition}: la condición en caso de IF/ELSE IF (null si es ELSE)</li>
     *   <li>{@code expression}: la expresión dentro de llaves asociada al bloque</li>
     * </ul>
     */
    private static class Branch {
        /** La palabra clave del bloque: "IF", "ELSE IF" o "ELSE". */
        final String keyword;
        /** La condición (solo para IF/ELSE IF); {@code null} si es ELSE. */
        final String condition;

        /** La expresión a ejecutar en caso de que la condición sea verdadera (o defecto para ELSE). */
        final String expression;

        /**
         * Constructor que inicializa un objeto {@code Branch} con sus propiedades.
         *
         * @param keyword    "IF", "ELSE IF" o "ELSE"
         * @param condition  condición del bloque (o {@code null} si es ELSE)
         * @param expression expresión dentro de llaves
         */
        Branch(String keyword, String condition, String expression) {
            this.keyword = keyword;
            this.condition = condition;
            this.expression = expression;
        }
    }

}

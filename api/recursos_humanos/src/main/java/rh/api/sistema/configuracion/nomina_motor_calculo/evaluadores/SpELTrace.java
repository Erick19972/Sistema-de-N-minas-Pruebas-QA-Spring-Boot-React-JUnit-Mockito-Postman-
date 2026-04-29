package rh.api.sistema.configuracion.nomina_motor_calculo.evaluadores;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.extern.slf4j.Slf4j;

import org.springframework.expression.spel.support.StandardEvaluationContext;

/**
 * Registro y trazabilidad extendida para ejecución de expresiones SpEL.
 * Incluye sustitución de variables y valores evaluados.
 */
@Slf4j
public final class SpELTrace {


    
    /** Traza por hilo (aislada por evaluación) */
    private static final ThreadLocal<List<String>> TRACE_LOG =
            ThreadLocal.withInitial(ArrayList::new);

    /** Traza específica para variables seteadas */
    private static final ThreadLocal<List<String>> TRACE_VARIABLES =
            ThreadLocal.withInitial(ArrayList::new);

    /** Flag de activación por hilo */
    private static final ThreadLocal<Boolean> ENABLED =
            ThreadLocal.withInitial(() -> Boolean.FALSE);

    private SpELTrace() {}

    public static void enable() {
        ENABLED.set(Boolean.TRUE);
        TRACE_LOG.get().clear();
        TRACE_VARIABLES.get().clear();
        log.debug("[SpELTrace] Activado");
    }

    public static void disable() {
        ENABLED.set(Boolean.FALSE);
        log.debug("[SpELTrace] Desactivado");
    }

    public static boolean isEnabled() {
        return  ENABLED.get();
    }

    public static void log(String step, Object value) {
        if (!isEnabled()) return;
        TRACE_LOG.get().add(step + " => " + String.valueOf(value));
        log.debug("[SpELTrace] {} => {}", step, value);
    }

    /**  Traza separada para variables seteadas */
    public static void logVariable(String name, Object value) {
            if (!isEnabled()) return;
            TRACE_VARIABLES.get().add(name + " => " + String.valueOf(value));
            log.debug("[SpELTrace:VAR] {} => {}", name, value);
    }

    /** Obtiene la traza de pasos ejecutados */
    public static String getTrace() {
        List<String> traces = TRACE_LOG.get();
        if (traces == null || traces.isEmpty()) return "";

        String result = String.join("\n", traces);
        // Elimina saltos de línea al inicio o al final
        return result.replaceAll("^(\\r?\\n)+|(\\r?\\n)+$", "");
    }

    /** Obtiene la traza de variables seteadas */
    public static String getVariablesTrace() {
        List<String> vars = TRACE_VARIABLES.get();
        if (vars == null || vars.isEmpty()) return "";

        String result = String.join("\n", vars);
        return result.replaceAll("^(\\r?\\n)+|(\\r?\\n)+$", "");
    }

    public static void clear() {
        TRACE_LOG.get().clear();
        TRACE_VARIABLES.get().clear();
    }

    public static String substituteVariables(StandardEvaluationContext context, String expression) {
        if (!isEnabled() || expression == null) return expression;

        Pattern pattern = Pattern.compile("#[A-Za-z0-9_]+");
        Matcher matcher = pattern.matcher(expression);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String varName = matcher.group().substring(1);
            Object value = context.lookupVariable(varName);

            String replacement;
            if (value == null) {
                replacement = matcher.group() + "=null";
            } else if (value instanceof BigDecimal) {
                replacement = matcher.group() + "=" + ((BigDecimal) value).stripTrailingZeros().toPlainString();
            } else {
                replacement = matcher.group() + "=" + value.toString();
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}

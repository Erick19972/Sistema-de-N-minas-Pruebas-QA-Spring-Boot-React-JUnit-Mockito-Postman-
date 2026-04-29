package rh.api.sistema.configuracion.nomina_motor_calculo.util;

import java.math.BigDecimal;

public class BigDecimalUtils {
    private BigDecimalUtils() {
    }

    /** Devuelve v o BigDecimal.ZERO si es null. */
    public static BigDecimal nvl(BigDecimal v) {
        return v != null ? v : BigDecimal.ZERO;
    }

    /** true si v es null o == 0. */
    public static boolean isNullOrZero(BigDecimal v) {
        return v == null || v.compareTo(BigDecimal.ZERO) == 0;
    }

    /** Suma null-safe. */
    public static BigDecimal add(BigDecimal a, BigDecimal b) {
        return nvl(a).add(nvl(b));
    }

    /** Resta null-safe: a - b. */
    public static BigDecimal subtract(BigDecimal a, BigDecimal b) {
        return nvl(a).subtract(nvl(b));
    }

    /** Multiplicación null-safe. */
    public static BigDecimal multiply(BigDecimal a, BigDecimal b) {
        return nvl(a).multiply(nvl(b));
    }

}

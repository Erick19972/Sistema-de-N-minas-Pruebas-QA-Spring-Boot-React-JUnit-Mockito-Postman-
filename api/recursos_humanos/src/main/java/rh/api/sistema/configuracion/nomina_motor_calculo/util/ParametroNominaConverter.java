package rh.api.sistema.configuracion.nomina_motor_calculo.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoDato;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorParametroDTO;

public class ParametroNominaConverter {
    private static final DateTimeFormatter FECHA_FORMATO = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final Pattern SPLIT_COMAS = Pattern.compile(",");
    private ParametroNominaConverter() {
        throw new UnsupportedOperationException("Esta es una clase utilitaria y no puede ser instanciada");
    }

    public static Map<String, Object> convertirListaAMap(List<NominaMotorParametroDTO> lista) {
        if (lista == null) return Collections.emptyMap();

        return lista.stream()
                .collect(Collectors.toMap(
                        NominaMotorParametroDTO::getClave,
                        dto -> convertir(dto.getValor(), dto.getTipoDato()),
                        (v1, v2) -> v1 // Si hay claves duplicadas, toma el primero
                ));
    }
    
    /**
     * Convierte el valor en String al tipo especificado por TipoDato.
     *
     * @param valor    El valor como String.
     * @param tipoDato El tipo de dato esperado.
     * @return El valor convertido al tipo Java correspondiente.
     * @throws IllegalArgumentException si el valor no es válido para el tipo especificado.
     */
    public static Object convertir(String valor, TipoDato tipoDato) {
        if (tipoDato == null) {
            throw new IllegalArgumentException("TipoDato no puede ser nulo");
        }
        if (valor == null) {
            return null;
        }
        switch (tipoDato) {
            case NUMERICO:
                return getValorNumerico(valor);
            case FECHA:
                return getValorFecha(valor);
            case BOOLEANO:
                return getValorBooleano(valor);
            case TEXTO:
                return valor;
            case IN_TEXTO:
                return getInString(valor);
            case IN_NUMERICO_ENTERO:
                return getInInteger(valor);
            case IN_NUMERICO_DECIMAL:
                return getInBigDecimal(valor);
            default:
                throw new IllegalArgumentException("TipoDato no soportado: " + tipoDato);
        }
    }

    public static BigDecimal getValorNumerico(String valor) {
        try {
            return new BigDecimal(valor);
        } catch (Exception ex) {
            throw new IllegalArgumentException("El valor [" + valor + "] no es numérico válido", ex);
        }
    }

    public static LocalDate getValorFecha(String valor) {
        try {
            return LocalDate.parse(valor, FECHA_FORMATO);
        } catch (Exception ex) {
            throw new IllegalArgumentException("El valor [" + valor + "] no es una fecha válida (esperado formato " + FECHA_FORMATO + ")", ex);
        }
    }

    public static Boolean getValorBooleano(String valor) {
        if ("true".equalsIgnoreCase(valor) || "false".equalsIgnoreCase(valor)) {
            return Boolean.parseBoolean(valor);
        }
        throw new IllegalArgumentException("El valor [" + valor + "] no es booleano válido (true/false)");
    }

    /**
     * Convierte "A, B , C" -> Set.of("A","B","C")
     * Ignora vacíos y espacios, preserva orden de aparición, elimina duplicados.
     */
    public static Set<String> getInString(String csv) {
        if (csv == null || csv.isBlank()) return Collections.emptySet();
        return SPLIT_COMAS.splitAsStream(csv)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * Convierte "1, 2 , 3" -> Set.of(1,2,3)
     */
    public static Set<Integer> getInInteger(String csv) {
        if (csv == null || csv.isBlank()) return Collections.emptySet();
        try {
            return SPLIT_COMAS.splitAsStream(csv)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Integer::valueOf)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Lista IN_INTEGER inválida: [" + csv + "]", ex);
        }
    }

    /**
     * Convierte "10.50, 0 , 3.1416" -> Set.of(10.50, 0, 3.1416)
     */
    public static Set<BigDecimal> getInBigDecimal(String csv) {
        if (csv == null || csv.isBlank()) return Collections.emptySet();
        try {
            return SPLIT_COMAS.splitAsStream(csv)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(BigDecimal::new)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Lista IN_BIGDECIMAL inválida: [" + csv + "]", ex);
        }
    }
}

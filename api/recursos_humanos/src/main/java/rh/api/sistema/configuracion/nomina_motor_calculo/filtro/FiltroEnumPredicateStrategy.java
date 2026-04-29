package rh.api.sistema.configuracion.nomina_motor_calculo.filtro;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.EnumPath;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.PathBuilder;


/**
 * Estrategia para campos Enum con soporte para: "=", "!=", "in", "not in".
 * Tipada al enum concreto para que in/not in no den error de tipos.
 */
public final class FiltroEnumPredicateStrategy<E extends Enum<E>> implements FiltroPredicateStrategy {

    private final Class<E> enumClass;

    public FiltroEnumPredicateStrategy(Class<E> enumClass) {
        if (enumClass == null || !enumClass.isEnum()) {
            throw new IllegalArgumentException("Se requiere una clase enum válida");
        }
        this.enumClass = enumClass;
    }

    @Override
    public Predicate build(PathBuilder<?> pathBuilder, String campo, String operador, String valor) {
        EnumPath<E> enumPath = pathBuilder.getEnum(campo, enumClass);

        switch (operador.toLowerCase()) {
            case "=": {
                E e = parseEnumSafe(enumClass, valor);
                return e != null ? enumPath.eq(e) : Expressions.FALSE.isTrue();
            }
            case "!=": {
                E e = parseEnumSafe(enumClass, valor);
                return e != null ? enumPath.ne(e) : Expressions.FALSE.isTrue();
            }
            case "in": {
                List<E> values = splitAndParseSafe(enumClass, valor);
                return !values.isEmpty() ? enumPath.in(values) : Expressions.FALSE.isTrue();
            }
            case "not in": {
                List<E> values = splitAndParseSafe(enumClass, valor);
                return !values.isEmpty() ? enumPath.notIn(values) : Expressions.FALSE.isTrue();
            }
            default:
                throw new UnsupportedOperationException("Operador no soportado para enums: " + operador);
        }
    }

    private static <E extends Enum<E>> List<E> splitAndParseSafe(Class<E> enumType, String csv) {
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(v -> parseEnumSafe(enumType, v))
                .filter(e -> e != null)
                .collect(Collectors.toList());
    }

    /** Devuelve null si el valor no existe en el enum (case-insensitive) */
    private static <E extends Enum<E>> E parseEnumSafe(Class<E> enumType, String raw) {
        for (E c : enumType.getEnumConstants()) {
            if (c.name().equalsIgnoreCase(raw)) {
                return c;
            }
        }
        return null; // Valor inválido
    }
}
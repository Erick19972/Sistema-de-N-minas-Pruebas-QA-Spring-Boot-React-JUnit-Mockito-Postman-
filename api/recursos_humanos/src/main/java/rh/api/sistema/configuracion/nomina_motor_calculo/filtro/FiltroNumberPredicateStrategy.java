package rh.api.sistema.configuracion.nomina_motor_calculo.filtro;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.NumberPath;
import com.querydsl.core.types.dsl.PathBuilder;

public class FiltroNumberPredicateStrategy<T extends Number & Comparable<T>> implements FiltroPredicateStrategy{
    private final Class<T> clazz;
    private final Function<String, T> parser;

    public FiltroNumberPredicateStrategy(Class<T> clazz, Function<String, T> parser) {
        this.clazz = clazz;
        this.parser = parser;
    }

    @Override
    public Predicate build(PathBuilder<?> pathBuilder, String campo, String operador, String valor) {
        NumberPath<T> path = pathBuilder.getNumber(campo, clazz);

        List<T> valores = Arrays.stream(valor.split(","))
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .map(parser)
                .toList();

        T val = valores.isEmpty() ? null : valores.get(0);

        return switch (operador.toLowerCase()) {
            case "=" -> path.eq(val);
            case "!=" -> path.ne(val);
            case ">" -> path.gt(val);
            case ">=" -> path.goe(val);
            case "<" -> path.lt(val);
            case "<=" -> path.loe(val);
            case "in" -> path.in(valores);
            case "not in" -> path.notIn(valores);
            case "is null" -> path.isNull();
            case "is not null" -> path.isNotNull();
            default -> throw new IllegalArgumentException("Operador no válido para numérico: " + operador);
        };
    }
}

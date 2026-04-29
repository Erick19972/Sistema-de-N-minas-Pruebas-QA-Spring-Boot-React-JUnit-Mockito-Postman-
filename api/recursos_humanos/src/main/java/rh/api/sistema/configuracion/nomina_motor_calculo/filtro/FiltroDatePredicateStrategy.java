package rh.api.sistema.configuracion.nomina_motor_calculo.filtro;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.DatePath;
import com.querydsl.core.types.dsl.PathBuilder;

public class FiltroDatePredicateStrategy implements FiltroPredicateStrategy {

    @Override
    public Predicate build(PathBuilder<?> pathBuilder, String campo, String operador, String valor) {
        DatePath<LocalDate> path = pathBuilder.getDate(campo, LocalDate.class);

        if ("is null".equalsIgnoreCase(operador)) return path.isNull();
        if ("is not null".equalsIgnoreCase(operador)) return path.isNotNull();

        LocalDate date;
        try {
            date = LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha inválida. Usa yyyy-MM-dd", e);
        }

        return switch (operador.toLowerCase()) {
            case "=" -> path.eq(date);
            case "!=" -> path.ne(date);
            case ">" -> path.gt(date);
            case ">=" -> path.goe(date);
            case "<" -> path.lt(date);
            case "<=" -> path.loe(date);
            default -> throw new IllegalArgumentException("Operador no válido para fecha: " + operador);
        };
    }
    
}

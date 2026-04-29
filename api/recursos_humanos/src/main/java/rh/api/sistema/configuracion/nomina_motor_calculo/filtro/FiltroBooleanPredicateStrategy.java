package rh.api.sistema.configuracion.nomina_motor_calculo.filtro;

import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanPath;
import com.querydsl.core.types.dsl.PathBuilder;

public class FiltroBooleanPredicateStrategy implements FiltroPredicateStrategy{
    @Override
    public Predicate build(PathBuilder<?> pathBuilder, String campo, String operador, String valor) {
        BooleanPath path = pathBuilder.getBoolean(campo);
        return switch (operador.toLowerCase()) {
            case "=" -> path.eq(Boolean.parseBoolean(valor));
            case "!=" -> path.ne(Boolean.parseBoolean(valor));
            case "is null" -> path.isNull();
            case "is not null" -> path.isNotNull();
            default -> throw new IllegalArgumentException("Operador no válido para booleano: " + operador);
        };
    }
}

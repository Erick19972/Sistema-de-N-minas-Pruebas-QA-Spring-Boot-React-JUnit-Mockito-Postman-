package rh.api.sistema.configuracion.nomina_motor_calculo.filtro;

import java.util.Arrays;

import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.core.types.dsl.StringPath;

public class FiltroStringPredicateStrategy implements FiltroPredicateStrategy{

    @Override
    public Predicate build(PathBuilder<?> pathBuilder, String campo, String operador, String valor) {
    StringPath path = pathBuilder.getString(campo);
        return switch (operador.toLowerCase()) {
            case "=" -> path.eq(valor);
            case "!=" -> path.ne(valor);
            case "like" -> path.containsIgnoreCase(valor);
            case "in" -> path.in(Arrays.stream(valor.split(",")).map(String::trim).toList());
            case "not in" -> path.notIn(Arrays.stream(valor.split(",")).map(String::trim).toList());
            case "is null" -> path.isNull();
            case "is not null" -> path.isNotNull();
            default -> throw new IllegalArgumentException("Operador no válido para String: " + operador);
        };
    }
    
}

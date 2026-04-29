package rh.api.sistema.configuracion.nomina_motor_calculo.filtro;

import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.PathBuilder;

public interface FiltroPredicateStrategy {
    Predicate build(PathBuilder<?> pathBuilder, String campo, String operador, String valor);
}
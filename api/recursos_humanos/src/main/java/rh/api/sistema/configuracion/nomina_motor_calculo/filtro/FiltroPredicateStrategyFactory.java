package rh.api.sistema.configuracion.nomina_motor_calculo.filtro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.PathBuilder;

public class FiltroPredicateStrategyFactory {
    private static final Map<Class<?>, FiltroPredicateStrategy> estrategias = new HashMap<>();
    private static final Map<Class<?>, FiltroPredicateStrategy> enumCache = new ConcurrentHashMap<>();

    static {
        estrategias.put(String.class, new FiltroStringPredicateStrategy());
        estrategias.put(Long.class, new FiltroNumberPredicateStrategy<>(Long.class, Long::valueOf));
        estrategias.put(Integer.class, new FiltroNumberPredicateStrategy<>(Integer.class, Integer::valueOf));
        estrategias.put(BigDecimal.class, new FiltroNumberPredicateStrategy<>(BigDecimal.class, BigDecimal::new));
        estrategias.put(Boolean.class, new FiltroBooleanPredicateStrategy());
        estrategias.put(LocalDate.class, new FiltroDatePredicateStrategy());
    }

    public static FiltroPredicateStrategy getStrategy(Class<?> tipo) {
        if (tipo.isEnum()) {
            // Cachea una estrategia por cada Enum concreto
            return enumCache.computeIfAbsent(tipo, FiltroPredicateStrategyFactory::enumStrategyUnchecked);
        }

        FiltroPredicateStrategy estrategia = estrategias.get(tipo);
        if (estrategia == null) {
            throw new UnsupportedOperationException("Tipo no soportado: " + tipo.getSimpleName());
        }
        return estrategia;
    }

    public static Predicate build(PathBuilder<?> pathBuilder, String campo, Class<?> tipo, String operador, String valor) {
        return getStrategy(tipo).build(pathBuilder, campo, operador, valor);
    }
    
    @SuppressWarnings("unchecked")
    private static <E extends Enum<E>> FiltroPredicateStrategy enumStrategyUnchecked(Class<?> tipo) {
        return new FiltroEnumPredicateStrategy<>((Class<E>) tipo);
    }
}

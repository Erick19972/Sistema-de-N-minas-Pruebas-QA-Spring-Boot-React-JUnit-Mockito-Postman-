package rh.api.sistema.configuracion.constantes;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public enum TipoMovimientoRevisionNomina {

    ALTA_EMPLEADO(1L),
    BAJA_EMPLEADO(2L),
    PAGO_BONOS           (3L),
    DESCUENTO_FALTAS    (4L);
    ;



    private final Long id;

    TipoMovimientoRevisionNomina(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    private static final Map<Long, TipoMovimientoRevisionNomina> LOOKUP = new HashMap<>();

    static {
        for (TipoMovimientoRevisionNomina mov : TipoMovimientoRevisionNomina.values()) {
            LOOKUP.put(mov.id, mov);
        }
    }

    // Retorna el enum si existe, o null si no está
    public static TipoMovimientoRevisionNomina get(Long id) {
        return LOOKUP.get(id);
    }

    // Alternativa más segura con Optional
    public static Optional<TipoMovimientoRevisionNomina> of(Long id) {
        return Optional.ofNullable(LOOKUP.get(id));
    }

}

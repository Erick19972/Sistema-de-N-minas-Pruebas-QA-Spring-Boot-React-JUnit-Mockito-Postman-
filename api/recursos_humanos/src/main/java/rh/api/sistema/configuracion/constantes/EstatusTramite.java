package rh.api.sistema.configuracion.constantes;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public enum EstatusTramite {

    EN_PROCESO              ("EN_PROCESO"),
    VALIDACION              ("VALIDACION"),
    FIRMA_ELECTRONICA       ("FIRMA_ELECTRONICA"),
    APLICAR_MOVIMIENTOS     ("APLICAR_MOVIMIENTOS"),
    FINALIZADO              ("FINALIZADO"),
    RECHAZADO               ("RECHAZADO");


    private final String str;

    EstatusTramite (String str) {
        this.str = str;
    }

    public String getStr() {
        return str;
    }

    private static final Map<String, EstatusTramite> LOOKUP = new HashMap<>();

    static {
        for (EstatusTramite estatusTramite : EstatusTramite.values()) {
            LOOKUP.put(estatusTramite.str, estatusTramite);
        }
    }

    // Retorna el enum si existe, o null si no está
    public static EstatusTramite get(Integer str) {
        return LOOKUP.get(str);
    }

    // Alternativa más segura con Optional
    public static Optional<EstatusTramite> of(String str) {
        return Optional.ofNullable(LOOKUP.get(str));
    }
    
}

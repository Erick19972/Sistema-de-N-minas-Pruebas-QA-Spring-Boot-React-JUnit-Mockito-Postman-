package rh.api.sistema.configuracion.constantes;

public enum TipoTramite {

    TRAMITE("1");

    private final String id;

    TipoTramite(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}

package rh.api.sistema.configuracion.constantes;

public enum TipoFolio {

    FILIACION("2"),
    TRAMITE("3"),
    FUP("1"),
    ORDEN_PRESENTACION("4");

    private final String id;

    TipoFolio(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
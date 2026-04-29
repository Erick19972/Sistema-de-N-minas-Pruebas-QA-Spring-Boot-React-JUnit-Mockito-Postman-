package rh.api.sistema.configuracion.constantes;

public enum TipoNota {

    FILIACION_DOCUMENTOS (1),
    ALTAS_INICIALES_DURACION_6_MESES(2),
    RECHAZO_FIRMA_ELECTRONICA (3),
    CORRECCION_PAGOS (4);

    private final Integer id;

    TipoNota(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

}

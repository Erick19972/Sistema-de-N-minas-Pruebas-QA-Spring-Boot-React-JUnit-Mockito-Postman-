package rh.api.sistema.configuracion.constantes;

public enum ParametrosSistema {

    PERSONA_AUTORIZA_FILIACION (6),
    PUESTO_AUTORIZA_FILIACION(12),
    PERSONA_AUTORIZA_ORDEN(13),
    PUESTO_AUTORIZA_ORDEN(14),
    CODIGOS_ESTATALES_EXCLUIDOS_CARGA_MASIVA(16),

    // ← ESTE ES EL QUE TE FALTA
    MES_ANIO_REINICIO_FOLIO_ORDEN_PRESENTACION(17);

    private final Integer id;

    ParametrosSistema(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

}

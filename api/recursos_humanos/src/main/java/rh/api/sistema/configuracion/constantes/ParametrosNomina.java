package rh.api.sistema.configuracion.constantes;

public enum ParametrosNomina {

    CLAVES_ESTATALES_EXCLUIDAS_CARGA_MASIVA (35);
    

    private final Integer id;

    ParametrosNomina(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

}

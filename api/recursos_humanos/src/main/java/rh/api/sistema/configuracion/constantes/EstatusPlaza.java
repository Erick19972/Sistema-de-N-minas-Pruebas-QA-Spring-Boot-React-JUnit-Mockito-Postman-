package rh.api.sistema.configuracion.constantes;

public enum EstatusPlaza {

    AUTORIZADA (1L),
    OCUPADA (2L),
    CANCELADA (3L),
    VACANTE (4L);

    private final Long id;

    EstatusPlaza(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

}

package rh.api.sistema.configuracion.centros_trabajo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class TipoCentroTrabajo {

    private Integer idTipoCentroTrabajo;
    private String nivelEducativo;
    private String modalidad;
    private Integer alumnosXGrupo;

    private Integer idCentroTrabajo;

}

package rh.api.sistema.configuracion.procesos_altas;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateVacanteRequest {
    private String rfc;
    private String tipoPersonal;
}

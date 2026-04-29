package rh.api.sistema.configuracion.tramiteEmpleado;

import lombok.Data;

@Data
public class CambiaEstatusTramiteRequest {

    private Integer idTramiteEmpleado;
    private String estatus;

}

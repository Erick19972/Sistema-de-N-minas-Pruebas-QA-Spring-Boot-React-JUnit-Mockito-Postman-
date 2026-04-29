package rh.api.sistema.configuracion.tramiteEmpleado;

import lombok.Data;

@Data
public class TramiteRequest {

    private Integer tipoTramiteId;
    private Integer numeroEmpleadoId;
    private Boolean conOrden;
    private Boolean conVacante;

}

package rh.api.sistema.configuracion.tramiteEmpleado;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TramitesFiltradoRequest {

    public String rfc;
    public String estatus;
}
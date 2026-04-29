package rh.api.sistema.configuracion.plazas.interfaces;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmpleadoPlazaData {
    
    private Integer empleadoId;
    private Long plazaId;
    private Long centroTrabajoId;
    private Date fechaInicio;
    private Date fechaFin;
}

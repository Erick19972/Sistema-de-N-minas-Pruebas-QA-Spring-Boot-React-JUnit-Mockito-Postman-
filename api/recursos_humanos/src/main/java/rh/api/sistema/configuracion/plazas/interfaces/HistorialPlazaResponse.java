package rh.api.sistema.configuracion.plazas.interfaces;

import java.util.List;
import rh.api.sistema.configuracion.empleado.dto.EmpleadoPlazaProjection;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HistorialPlazaResponse extends PlazaEmpleadoResponse{

    List<EmpleadoPlazaProjection> empleados_historicos;
    
}

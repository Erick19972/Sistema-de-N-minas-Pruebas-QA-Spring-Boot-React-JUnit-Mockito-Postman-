package rh.api.sistema.configuracion.capital_humano.interfaces;

import java.util.List;
import rh.api.sistema.configuracion.empleado.dto.EmpleadoPlazaProjection;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HistorialCapitalHumanoPlazaResponse extends CapitalHumanoEmpleadoResponse{

    List<EmpleadoPlazaProjection> empleados_historicos;
    
}

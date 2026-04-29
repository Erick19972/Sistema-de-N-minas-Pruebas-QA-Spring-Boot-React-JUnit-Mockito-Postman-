package rh.api.sistema.configuracion.plazas.interfaces;

import java.util.List;
import java.util.Optional;

import rh.api.sistema.configuracion.empleado.dto.EmpleadoPlazaProjection;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlazaEmpleadoResponse {
    
    PlazaDTO plaza;

    List<EmpleadoPlazaProjection> empleadoActual;
}

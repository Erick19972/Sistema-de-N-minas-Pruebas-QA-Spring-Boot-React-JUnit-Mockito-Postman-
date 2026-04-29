package rh.api.sistema.configuracion.capital_humano.interfaces;

import java.util.List;
import java.util.Optional;

import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaDTO;
import rh.api.sistema.configuracion.empleado.dto.EmpleadoPlazaProjection;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CapitalHumanoEmpleadoResponse {
    
    DatosCapitalHumanoPlazaDTO plaza;

    List<EmpleadoPlazaProjection> empleadoActual;
}

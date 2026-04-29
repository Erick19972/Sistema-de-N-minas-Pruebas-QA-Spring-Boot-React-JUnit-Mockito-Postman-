package rh.api.sistema.configuracion.empleado.interfaces;

import java.util.List;

import rh.api.sistema.configuracion.plazas.interfaces.PlazaEmpleadoProjection;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmpleadoPlazaHistoricoResponse  extends EmpleadoPlazaResponse{

     List<PlazaEmpleadoProjection> plazas_historicas;

}

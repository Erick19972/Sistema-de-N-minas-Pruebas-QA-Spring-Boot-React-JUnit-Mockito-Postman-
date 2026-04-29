package rh.api.sistema.configuracion.empleado.interfaces;

import java.util.List;

import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaProyection;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmpleadoCapitalHumanoPlazaHistoricoResponse  extends EmpleadoCapitalHumanoPlazaResponse{

     List<DatosCapitalHumanoPlazaProyection> plazas_historicas;

}

package rh.api.sistema.configuracion.empleado.interfaces;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaDTO;
import rh.core.persistence.model.EmpleadoEntity;

@Getter
@Setter
public class EmpleadoCapitalHumanoPlazaResponse {
   
    EmpleadoEntity empleado;

    List<DatosCapitalHumanoPlazaDTO> plazas_actuales;

}

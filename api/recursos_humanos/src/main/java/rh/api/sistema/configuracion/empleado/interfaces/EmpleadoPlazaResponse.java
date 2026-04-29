package rh.api.sistema.configuracion.empleado.interfaces;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import rh.api.sistema.configuracion.plazas.interfaces.EmpleadoPlazaDTO;
import rh.core.persistence.model.EmpleadoEntity;

@Getter
@Setter
public class EmpleadoPlazaResponse {
   
    EmpleadoEntity empleado;

    List<EmpleadoPlazaDTO> plazas_actuales;

}

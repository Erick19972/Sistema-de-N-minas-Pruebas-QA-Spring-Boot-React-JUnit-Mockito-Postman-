package rh.api.sistema.configuracion.empleado.dto;

import lombok.Data;
import rh.api.sistema.configuracion.plazas.interfaces.EmpleadoPlazaDTO;
import rh.core.persistence.model.EmpleadoEntity;

import java.util.List;

@Data
public class EmpleadoPlazaBusquedaDTO {
    private EmpleadoEntity empleado;
    private List<EmpleadoPlazaDTO> plazas;
}
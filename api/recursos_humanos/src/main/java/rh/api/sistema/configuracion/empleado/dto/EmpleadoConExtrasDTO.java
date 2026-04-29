package rh.api.sistema.configuracion.empleado.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Data;
import rh.core.persistence.model.EmpleadoEntity;

@Data
public class EmpleadoConExtrasDTO {
    @JsonUnwrapped
    private EmpleadoEntity empleado;

    // Campos extra calculados
    private String centroTrabajo;
    private String tipoRegistro;
}

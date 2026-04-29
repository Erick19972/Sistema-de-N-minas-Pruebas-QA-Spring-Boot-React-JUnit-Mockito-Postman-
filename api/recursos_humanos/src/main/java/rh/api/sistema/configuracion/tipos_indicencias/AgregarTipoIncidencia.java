package rh.api.sistema.configuracion.tipos_indicencias;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class AgregarTipoIncidencia {
    
    @NotEmpty
    private String clave;

    @NotEmpty
    private String descripcion;
}

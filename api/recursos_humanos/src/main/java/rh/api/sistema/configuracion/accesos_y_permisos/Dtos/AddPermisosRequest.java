package rh.api.sistema.configuracion.accesos_y_permisos.Dtos;

import lombok.Data;
import java.util.List;

@Data
public class AddPermisosRequest {
    /**
     * Lista de IDs de permisos a asignar al rol.
     */
    private List<Long> permisosIds;
}

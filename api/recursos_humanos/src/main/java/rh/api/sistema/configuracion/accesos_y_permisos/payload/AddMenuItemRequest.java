package rh.api.sistema.configuracion.accesos_y_permisos.payload;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AddMenuItemRequest {
    private Long rolSistemaId;
    private ArrayList<Integer> lstMenus;
}

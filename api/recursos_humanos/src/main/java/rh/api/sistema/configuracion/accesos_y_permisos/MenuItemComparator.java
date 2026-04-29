package rh.api.sistema.configuracion.accesos_y_permisos;

import rh.api.sistema.configuracion.accesos_y_permisos.payload.MenuItemsResponse;

import java.util.Comparator;

public class MenuItemComparator implements Comparator<MenuItemsResponse> {
    public int compare(MenuItemsResponse e1, MenuItemsResponse e2) {
        return e1.getSecuencia().compareTo(e2.getSecuencia());
    }
}

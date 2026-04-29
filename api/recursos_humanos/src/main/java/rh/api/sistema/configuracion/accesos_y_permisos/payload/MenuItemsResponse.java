package rh.api.sistema.configuracion.accesos_y_permisos.payload;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import rh.core.persistence.model.MenuItem;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MenuItemsResponse {

    private Integer id;
    private String tipoItem;
    private String icono;
    private String link;
    private String bgImagen;
    private Integer secuencia;
    private Integer parentId;
    private Boolean habilitado;
    private String title;
    private List<MenuItemsResponse> subItems;

 //   public void MenuItemsResponse(){}

    public MenuItemsResponse( MenuItem menuItem ){

        this.id = menuItem.getId();
        this.tipoItem = menuItem.getTipoItem() ;
        this.icono = menuItem.getIcono();
        this.link = menuItem.getLink();
        this.bgImagen = menuItem.getBgImagen();
        this.secuencia = menuItem.getSecuencia();
        this.parentId = menuItem.getParentId();
        this.habilitado = menuItem.getHabilitado();
        this.title = menuItem.getTitle();
        this.subItems = new ArrayList<MenuItemsResponse>();

    }

}

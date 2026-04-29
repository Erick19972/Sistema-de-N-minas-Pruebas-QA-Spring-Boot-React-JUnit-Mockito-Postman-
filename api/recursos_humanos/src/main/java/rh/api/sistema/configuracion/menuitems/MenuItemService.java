package rh.api.sistema.configuracion.menuitems;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.MenuItem;
import rh.core.persistence.repository.MenuItemRepository;

@Service
public class MenuItemService {

    @Autowired
    MenuItemRepository menuItemRepository;

    public MenuItem saveMenuItem( MenuItem menuitem ){

        MenuItem item = menuItemRepository.save(menuitem);

        return menuItemRepository.findById(item.getId()).orElseThrow(()->new IllegalArgumentException("MenuItem Not found"));

    }

    public MenuItem updateMenuItem( Integer menuItemId, MenuItem menuitem ){

        menuItemRepository.updateMenuItem(menuItemId, menuitem.getHabilitado(),menuitem.getTipoItem(), menuitem.getBgImagen(),
                            menuitem.getLink(),menuitem.getIcono(),menuitem.getSecuencia(),menuitem.getTitle(), menuitem.getParentId());

        return menuItemRepository.findById(menuitem.getId()).orElseThrow(()->new IllegalArgumentException("MenuItem Not found"));

    }


}

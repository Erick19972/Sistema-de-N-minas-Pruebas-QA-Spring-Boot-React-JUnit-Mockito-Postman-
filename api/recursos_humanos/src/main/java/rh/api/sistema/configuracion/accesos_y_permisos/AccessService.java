package rh.api.sistema.configuracion.accesos_y_permisos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.accesos_y_permisos.payload.AddMenuItemRequest;
import rh.api.sistema.configuracion.accesos_y_permisos.payload.MenuItemsResponse;
import rh.core.persistence.model.MenuItem;
import rh.core.persistence.model.RolSistema;
import rh.core.persistence.repository.MenuItemRepository;
import rh.core.persistence.repository.RolSistemaRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccessService {

    @Autowired
    RolSistemaRepository rolsistemarepository;

    @Autowired
    MenuItemRepository menuItemRepository;

    public List<RolSistema> lstRoles(){
        return rolsistemarepository.findAll();
    }

    public List<MenuItemsResponse> saveMenuItems(Long rolSistemaId, AddMenuItemRequest request ){

        rolsistemarepository.deleteAccessFromRolSistema(rolSistemaId);

        for(Integer menuId: request.getLstMenus()) {

            rolsistemarepository.insertAccessFromRolSistema(rolSistemaId, menuId);

        }

        RolSistema rolSistema = rolsistemarepository.findById(rolSistemaId).orElseThrow(()->new IllegalArgumentException("Position Not found"));

        List<MenuItem> lstMenu = new ArrayList<MenuItem>();

        lstMenu.addAll( rolSistema.getMenuItems());

        List<MenuItemsResponse>lstMenuItems = createList( lstMenu, false );

        Collections.sort(lstMenuItems, new MenuItemComparator());

        return lstMenuItems;

    }

    public List<MenuItemsResponse> getInitMenus( String getAll ){
        if (getAll == null) {

            /*Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (!(authentication instanceof AnonymousAuthenticationToken)) {
                UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

                System.out.println("UserId: " + userDetails.getId());

                System.out.println("JobPosition: " + userDetails.getJobPositionId() + " - " + userDetails.getJobPositionName());*/

                RolSistema rolsistema = rolsistemarepository.findById(1L).orElseThrow(() -> new IllegalArgumentException("Position Not found"));

                List<MenuItem> lstMenu = new ArrayList<MenuItem>();

                lstMenu.addAll(rolsistema.getMenuItems());

                List<MenuItemsResponse> lstMenuItems = createList(lstMenu, false);

                Collections.sort(lstMenuItems, new MenuItemComparator());

                return lstMenuItems;

            // }

            // ArrayList<MenuItemsResponse> lstMenu = new ArrayList<MenuItemsResponse>();

            // return lstMenu;

        } else if (getAll != null && Boolean.parseBoolean(getAll)) {

            List<MenuItem> newLst = menuItemRepository.findAll();

            List<MenuItemsResponse> lstMenuItems = createList(newLst, Boolean.parseBoolean(getAll));

            Collections.sort(lstMenuItems, new MenuItemComparator());

            return lstMenuItems;

        }

        ArrayList<MenuItemsResponse> lstMenu = new ArrayList<>();

        return lstMenu;

    }

    public List<MenuItemsResponse> getMenuItemsByPosition( Long positionId ){

        RolSistema rolSistemaId = rolsistemarepository.findById(positionId).orElseThrow(()->new IllegalArgumentException("Position Not found"));

        List<MenuItem> lstMenu = new ArrayList<MenuItem>();

        lstMenu.addAll( rolSistemaId.getMenuItems());

        List<MenuItemsResponse>lstMenuItems = createList( lstMenu, false );

        Collections.sort(lstMenuItems, new MenuItemComparator());

        return lstMenuItems;

    }

    private List<MenuItemsResponse> createList(List<MenuItem> lstMenu, Boolean getAll ){

        List<MenuItemsResponse> lstMenuItems = new ArrayList<MenuItemsResponse>();

        if( getAll ){
            lstMenuItems = lstMenu.stream().filter( m -> (m.getParentId() == null) ).map(MenuItemsResponse::new).collect(Collectors.toList()) ;
        }else{
            lstMenuItems = lstMenu.stream().filter( m -> (m.getHabilitado() && m.getParentId() == null) ).map(MenuItemsResponse::new).collect(Collectors.toList()) ;
        }

        for( MenuItemsResponse menu : lstMenuItems ){
            addMenus( menu, lstMenu );
        }

        return lstMenuItems;

    }

    private void addMenus( MenuItemsResponse menu, List<MenuItem> lst ){

        List<MenuItemsResponse> subItems = lst.stream().filter( m ->  ( m.getParentId() != null && m.getParentId().equals(menu.getId())) ).map(MenuItemsResponse::new).collect(Collectors.toList());

        Collections.sort(subItems, new MenuItemComparator());

        menu.setSubItems(  subItems  );

        for( MenuItemsResponse m : menu.getSubItems() ){
            addMenus( m, lst );
        }

    }
}

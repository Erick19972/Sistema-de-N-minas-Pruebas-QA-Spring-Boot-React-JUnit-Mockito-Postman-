package rh.api.sistema.configuracion.accesos_y_permisos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.sistema.configuracion.accesos_y_permisos.payload.AddMenuItemRequest;
import rh.api.sistema.configuracion.accesos_y_permisos.payload.MenuItemsResponse;
import rh.core.persistence.model.RolSistema;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/access")
public class AccessController {

    @Autowired
    AccessService accessService;

    @GetMapping("/rolsistema")
    public ResponseEntity<List<RolSistema>> getAllRolSistema() {

        List<RolSistema> lstRoles= accessService.lstRoles();

        return ResponseEntity.ok().body(lstRoles);

    }

    @PostMapping("/rolsistema/{rolSistemaId}")
    public ResponseEntity<List<MenuItemsResponse>> saveMenuItem(@PathVariable Long rolSistemaId, @RequestBody AddMenuItemRequest request ){

        List<MenuItemsResponse> lstMenuItem = accessService.saveMenuItems( rolSistemaId, request );

        return ResponseEntity.ok().body(lstMenuItem);

    }

    @GetMapping("/menuitems/{rolSistemaId}")
    public ResponseEntity<List<MenuItemsResponse>> getMenuItemByPosition( @PathVariable Long rolSistemaId ) {

        List<MenuItemsResponse> lstMenuItem = accessService.getMenuItemsByPosition(rolSistemaId);

        return ResponseEntity.ok().body(lstMenuItem);

    }

    @GetMapping("/menuitems")
    public ResponseEntity<List<MenuItemsResponse>> getInitMenu(@RequestParam(required = false,name = "getAll") String getAll) {

        List<MenuItemsResponse> lstMenuItem = accessService.getInitMenus(getAll);

        return ResponseEntity.ok().body(lstMenuItem);

    }
    
}

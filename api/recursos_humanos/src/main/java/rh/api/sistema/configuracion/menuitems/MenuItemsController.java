package rh.api.sistema.configuracion.menuitems;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.MenuItem;

import java.net.URI;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/menuitems")
public class MenuItemsController {

    @Autowired
    MenuItemService menuItemService;

    @PostMapping("")
    public ResponseEntity<MenuItem> saveMenuItem(@RequestBody MenuItem menuitem){

        MenuItem item = menuItemService.saveMenuItem( menuitem );

        return ResponseEntity.ok().body(item);

    }

    @PostMapping("/{menuItemId}")
    public ResponseEntity<MenuItem> updateMenuItem(@PathVariable("menuItemId") Integer menuItemId, @RequestBody MenuItem menuitem){

        MenuItem item = menuItemService.updateMenuItem( menuItemId, menuitem );

        return ResponseEntity.ok().body(item);

    }

}

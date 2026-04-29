package rh.api.sistema.configuracion.accesos_y_permisos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.sistema.configuracion.accesos_y_permisos.Dtos.AddPermisosRequest;
import rh.core.persistence.model.PermisosSistema;
import rh.core.persistence.model.RolPermiso;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/permisos")
public class PermisosController {

    @Autowired
    PermisosService permisosService;

    @GetMapping("/rol/{rolId}")
    public ResponseEntity<List<RolPermiso>> getAllByRoleId(@PathVariable Long rolId){

        List<RolPermiso> permisos = permisosService.getPermisosByRolId(rolId);
        return ResponseEntity.ok(permisos);

    }

    @GetMapping("/rol/{rolId}/pantalla/{pantallaId}")
    public ResponseEntity<List<RolPermiso>> getAllByRoleIdAndPantallaId(@PathVariable Long rolId, @PathVariable Long pantallaId){

        List<RolPermiso> permisos = permisosService.getPermisosByRolIdAndPantallaId(rolId, pantallaId);
        return ResponseEntity.ok(permisos);

    }

    /**
     * GET /api/permisos
     * @param habilitado (opcional) true = solo habilitados, false = solo deshabilitados, omitido = todos
     */
    @GetMapping
    public ResponseEntity<List<PermisosSistema>> getAllPermisos(
            @RequestParam(value = "habilitado", required = false) Boolean habilitado
    ) {
        List<PermisosSistema> permisos = permisosService.getPermisos(habilitado);
        return ResponseEntity.ok(permisos);
    }

    /**
     * Funcion para asignar permisos.
     * @param rolId
     * @param request
     * @return
     */
    @PostMapping("/rol/{rolId}")
    public ResponseEntity<Map<String,String>> savePermisosByRole(
            @PathVariable Long rolId,
            @RequestBody AddPermisosRequest request
    ) {
        permisosService.savePermisosByRole(rolId, request);
        return ResponseEntity.ok(Map.of("mensaje", "Permisos guardados con éxito"));
    }
}

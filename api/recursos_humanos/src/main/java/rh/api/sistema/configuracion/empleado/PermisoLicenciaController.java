package rh.api.sistema.configuracion.empleado;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.PermisoLicenciaEntity;

import java.time.LocalDate;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/empleados/{empleadoId}/permisos")
@Tag(name = "Permisos y Licencias")
public class PermisoLicenciaController {

    @Autowired
    private PermisoLicenciaService permisoService;

    @GetMapping
    @Operation(summary = "Obtener todos los permisos de un empleado")
    public ResponseEntity<?> obtenerPermisos(@PathVariable Integer empleadoId) {
        return permisoService.obtenerPermisosPorEmpleado(empleadoId);
    }

    @GetMapping("/filtrar")
    @Operation(summary = "Filtrar permisos por tipo y fechas")
    public ResponseEntity<?> filtrarPermisos(
            @PathVariable Integer empleadoId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return permisoService.filtrarPermisos(empleadoId, tipo, fechaInicio, fechaFin);
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo permiso")
    public ResponseEntity<?> guardarPermiso(
            @PathVariable Integer empleadoId,
            @RequestBody PermisoLicenciaEntity permiso) {
        return permisoService.guardarPermiso(empleadoId, permiso);
    }

    @PutMapping("/{permisoId}/estado")
    @Operation(summary = "Actualizar estado de un permiso")
    public ResponseEntity<?> actualizarEstadoPermiso(
            @PathVariable Integer empleadoId,
            @PathVariable Long permisoId,
            @RequestParam String nuevoEstado,
            @RequestParam(required = false) String observaciones) {
        return permisoService.actualizarEstadoPermiso(permisoId, nuevoEstado, observaciones);
    }
}

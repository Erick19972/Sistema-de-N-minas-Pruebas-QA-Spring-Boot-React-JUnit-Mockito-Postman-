package rh.api.sistema.configuracion.orden_presentacion;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/orden-docente")
public class OrdenDocenteController {

    private final OrdenDocenteService ordenDocenteService;

    @Autowired
    public OrdenDocenteController(OrdenDocenteService ordenDocenteService) {
        this.ordenDocenteService = ordenDocenteService;
    }

    @PostMapping
    @Operation(summary = "Guarda la orden docente y genera el PDF correspondiente")
    public ResponseEntity<?> guardarOrdenDocente(@Valid @RequestBody OrdenDocente ordenDocente) {
        return ordenDocenteService.guardarOrdenDocente(ordenDocente);
    }

    @PutMapping
    @Operation(summary = "Actualizar una orden docente existente")
    public ResponseEntity<?> actualizarOrdenDocente(@Valid @RequestBody OrdenDocente ordenDocente) {
        return ordenDocenteService.putOrdenDocente(ordenDocente);
    }

    @GetMapping
    @Operation(summary = "Obtiene la última orden de presentación registrada por RFC")
    public ResponseEntity<?> getOrdenByRfcAndIdTramiteEmpleado(
            @RequestParam(name = "rfc") String rfc,
            @RequestParam(name = "idTramiteEmpleado") Integer idTramiteEmpleado) {
        try {
            OrdenDocente ultimaOrden = ordenDocenteService.getOrdenByRfcAndIdTramiteEmpleado(rfc, idTramiteEmpleado);
            return ResponseEntity.ok(ultimaOrden);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al obtener la orden de presentación.");
        }
    }

    @DeleteMapping
    @Operation(summary = "Elimina el registro de una orden docente por RFC y trámite")
    public ResponseEntity<?> eliminarRegistroOrden(
            @RequestParam(name = "rfc") String rfc,
            @RequestParam(name = "idTramiteEmpleado") Integer idTramiteEmpleado) {
        return ordenDocenteService.deleteRegistroOrden(rfc, idTramiteEmpleado);
    }

}

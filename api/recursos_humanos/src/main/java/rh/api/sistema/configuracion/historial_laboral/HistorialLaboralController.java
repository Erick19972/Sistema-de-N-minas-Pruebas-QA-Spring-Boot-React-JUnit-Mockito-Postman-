package rh.api.sistema.configuracion.historial_laboral;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/empleados")
public class HistorialLaboralController {
    private final HistorialLaboralService service;

    /**
     * Constructor para inyectar el servicio de historial laboral
     * @param service
     */
    public HistorialLaboralController(HistorialLaboralService service) {
        this.service = service;
    }

    /**
     * Endpoint para obtener el historial laboral de un empleado por su ID
     * @param id
     * @return
     */
    @GetMapping("/{id}/historial/laboral")
    @Operation(summary = "Operaci\u00f3n para obtener el historial laboral de un empleado.")
    public ResponseEntity<?> obtenerHistorial(@PathVariable Integer id) {
        return service.obtenerHistorialLaboral(id);
    }
}

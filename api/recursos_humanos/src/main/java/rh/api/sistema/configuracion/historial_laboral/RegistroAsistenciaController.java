package rh.api.sistema.configuracion.historial_laboral;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.RegistroAsistenciaEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/empleados")
public class RegistroAsistenciaController {
    private final RegistroAsistenciaService service;

    /**
     * Constructor para inyectar el servicio de asistencia
     * @param service
     */
    public RegistroAsistenciaController(RegistroAsistenciaService service) {
        this.service = service;
    }

    /**
     * Endpoint para obtener el registro de asistencia de un empleado por su ID.
     * @param id
     * @return
     */
    @GetMapping("/{id}/asistencia")
    @Operation(summary = "Operaci\u00f3n para obtener el registro de asistencia de un empleado.")
    public ResponseEntity<?> obtenerAsistencia(@PathVariable Integer id) {
        return service.obtenerAsistencia(id);
    }
}

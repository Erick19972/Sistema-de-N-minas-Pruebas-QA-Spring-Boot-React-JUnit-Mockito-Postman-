package rh.api.sistema.configuracion.fup;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.MovimientoLaboralEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/movimientos/laborales")
public class MovimientoLaboralController {
    @Autowired
    private MovimientoLaboralService service;

    /**
     * Endpoint para obtener todos los movimientos.
     * @return Lista de movimientos.
     */    
    @GetMapping("/obtener")
    @Operation(summary = "Operación para obtener todos los movimientos")
    public ResponseEntity<List<MovimientoLaboralEntity>> obtenerTodos() {
        return ResponseEntity.ok(service.obtenerTodos());
    }

    /**
     * Endpoint para guardar un movimiento.
     * @param request Objeto con los datos del movimiento laboral.
     * @return ResponseEntity con el resultado de guardar el movimiento.
     * @throws Exception Si ocurre algún error inesperado.
     */    
    @PostMapping("/guardar/movimiento")
    @Operation(summary = "Operación para guardar un movimiento")
    public ResponseEntity<?> guardarMovimiento(@RequestBody MovimientoLaboralEntity request) {
        return service.guardar(request);
    }

    /**
     * Endpoint para actualizar un movimiento existente.
     * @param id ID del movimiento a actualizar.
     * @param movimiento Objeto con los datos actualizados del movimiento.
     * @return ResponseEntity con el resultado de actualizar el movimiento.
     * @throws Exception Si ocurre algún error inesperado.
     */   
    @PutMapping("/actualizar/{id}")
    @Operation(summary = "Operación para actualizar un movimiento existente")
    public ResponseEntity<?> actualizarMovimiento(@PathVariable Integer id, @RequestBody MovimientoLaboralEntity movimiento) {
        movimiento.setId(id);
        return service.actualizar(movimiento);
    }
}

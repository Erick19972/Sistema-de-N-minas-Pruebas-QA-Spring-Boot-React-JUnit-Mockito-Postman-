package rh.api.sistema.configuracion.empleado;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import rh.api.sistema.configuracion.empleado.interfaces.MovimientoEmpleadoDTO;
import java.util.List;

/**
 * Controlador para gestionar los movimientos de empleados.
 */
@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/movimiento/empleado")
public class MovimientoEmpleadoController {

    @Autowired
    private MovimientoEmpleadoService movimientoEmpleadoService;

    /**
     * Inserta un nuevo movimiento de empleado.
     * @param movimientoDTO Datos del movimiento a registrar.
     * @return ResponseEntity con el resultado de la operación.
     */
    @PostMapping("/inserta")
    @Operation(summary = "Operación para registrar un nuevo movimiento de empleado")
    public ResponseEntity<?> insertarMovimiento(@RequestBody MovimientoEmpleadoDTO movimientoDTO) {
        return movimientoEmpleadoService.insertarMovimiento(movimientoDTO);
    }

    /**
     * Actualiza un movimiento de empleado existente.
     *
     * @param idMovimiento Identificador del movimiento a actualizar.
     * @param movimientoDTO Datos actualizados del movimiento.
     * @return ResponseEntity con el resultado de la operación.
     */
    @PutMapping("/actualiza/{idMovimiento}")
    @Operation(summary = "Operación para actualizar un movimiento de empleado")
    public ResponseEntity<?> actualizarMovimiento(
            @PathVariable Integer idMovimiento, @RequestBody MovimientoEmpleadoDTO movimientoDTO) {
        return movimientoEmpleadoService.actualizarMovimiento(idMovimiento, movimientoDTO);
    }

    /**
     * Obtiene la lista de movimientos de un empleado.
     *
     * @param idNumeroEmpleado Identificador del empleado.
     * @return Lista de movimientos del empleado.
     */
    @GetMapping("/obtieneMovimiento/{idNumeroEmpleado}")
    @Operation(summary = "Operación para obtener los movimientos de un empleado")
    public List<MovimientoEmpleadoDTO> obtenerMovimientos(@PathVariable Integer idNumeroEmpleado) {
        return movimientoEmpleadoService.obtenerMovimientos(idNumeroEmpleado);
    }

    /**
     * Elimina un movimiento de empleado si su estado es "Pendiente".
     *
     * @param id Identificador del movimiento a eliminar.
     * @return ResponseEntity con el resultado de la operación.
     */
    @DeleteMapping("/eliminaMovimiento/{id}")
    @Operation(summary = "Operación para eliminar un movimiento de empleado")
    public ResponseEntity<?> eliminarMovimiento(@PathVariable Integer id) {
        return movimientoEmpleadoService.eliminarMovimiento(id);
    }
}

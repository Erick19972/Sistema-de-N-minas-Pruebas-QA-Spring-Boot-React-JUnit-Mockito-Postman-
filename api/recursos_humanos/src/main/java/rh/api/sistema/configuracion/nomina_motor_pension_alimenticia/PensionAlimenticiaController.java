package rh.api.sistema.configuracion.nomina_motor_pension_alimenticia;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.NominaMotorPensionAlimenticia;

import java.util.List;

@RestController
@RequestMapping("/api/nomina/pension-alimenticia")
public class PensionAlimenticiaController {

    private final PensionAlimenticiaService service;

    @Autowired
    public PensionAlimenticiaController(PensionAlimenticiaService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<NominaMotorPensionAlimenticia> crear(@RequestBody NominaMotorPensionAlimenticia pension) {
        if (pension == null) {
            return ResponseEntity.badRequest().build();
        }
        try {
            NominaMotorPensionAlimenticia creada = service.guardar(pension);
            return ResponseEntity.ok(creada);
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(null);
        }
    }

    // READ - Obtener por ID
    @GetMapping("/{id}")
    public ResponseEntity<NominaMotorPensionAlimenticia> obtenerPorId(@PathVariable Integer id) {
        return service.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<NominaMotorPensionAlimenticia> actualizar(
            @PathVariable Integer id,
            @RequestBody NominaMotorPensionAlimenticia pensionActualizada) {
        try {
            NominaMotorPensionAlimenticia actualizada = service.actualizar(id, pensionActualizada);
            return ResponseEntity.ok(actualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            service.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /api/nomina/pension-alimenticia
    @GetMapping
    public ResponseEntity<List<NominaMotorPensionAlimenticia>> obtenerTodos() {
        List<NominaMotorPensionAlimenticia> resultados = service.obtenerTodos();

        if (resultados == null || resultados.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(resultados);
    }
    

    // GET /api/nomina/pension-alimenticia/empleado/{idRegistroEmpleado}
    @GetMapping("/empleado/{idRegistroEmpleado}")
    public ResponseEntity<List<NominaMotorPensionAlimenticia>> obtenerPorEmpleadoId(
            @PathVariable Integer idRegistroEmpleado) {

        List<NominaMotorPensionAlimenticia> resultados = service.obtenerPorEmpleadoId(idRegistroEmpleado);

        if (resultados == null || resultados.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(resultados);
    }

}

package rh.api.sistema.configuracion.nomina_motor_calculo.nomina_motor_concepto_regla;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.NominaMotorConceptoRegla;
import rh.api.sistema.configuracion.nomina_motor_calculo.nomina_motor_concepto_regla.*;


import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "${cors.allowed-origins}")  
@RestController
@RequestMapping("/api/nomina-motor-reglas")
public class NominaMotorConceptoReglaController {

    @Autowired
    private NominaMotorConceptoReglaService service;

    // Crear
    @PostMapping
    public ResponseEntity<NominaMotorConceptoRegla> crearRegla(@RequestBody NominaMotorConceptoRegla regla) {
        return ResponseEntity.ok(service.save(regla));
    }

    // Obtener todos
    @GetMapping
    public ResponseEntity<List<NominaMotorConceptoRegla>> obtenerTodos() {
        return ResponseEntity.ok(service.findAll());
    }

    // Obtener por ID
    @GetMapping("/{id}")
    public ResponseEntity<NominaMotorConceptoRegla> obtenerPorId(@PathVariable Integer id) {
        Optional<NominaMotorConceptoRegla> regla = service.findById(id);
        return regla.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    // Actualizar
    @PutMapping("/{id}")
    public ResponseEntity<NominaMotorConceptoRegla> actualizarRegla(@PathVariable Integer id, @RequestBody NominaMotorConceptoRegla nuevaRegla) {
        try {
            return ResponseEntity.ok(service.update(id, nuevaRegla));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Eliminar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegla(@PathVariable Integer id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

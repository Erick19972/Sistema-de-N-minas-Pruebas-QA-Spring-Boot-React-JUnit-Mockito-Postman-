package rh.api.sistema.configuracion.nomina_motor_parametro;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.NominaMotorParametroEntity;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/api/nomina/parametro")
public class NominaMotorParametroController {

    @Autowired
    private NominaMotorParametroServiceUmaSalario service;

    // Obtener todos los parámetros
    @GetMapping
    public ResponseEntity<List<NominaMotorParametroEntity>> obtenerTodos() {
        return ResponseEntity.ok(service.obtenerTodos());
    }

    // Obtener parámetro por ID
    @GetMapping("/{id}")
    public ResponseEntity<NominaMotorParametroEntity> obtenerPorId(@PathVariable Integer id) {
        Optional<NominaMotorParametroEntity> entidad = service.obtenerPorId(id);
        return entidad.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Crear nuevo parámetro
      // POST - Guardar un nuevo parámetro
    @PostMapping
    public ResponseEntity<?> guardar(@RequestBody NominaMotorParametroEntity entidad) {
        try {
            NominaMotorParametroEntity entidadGuardada = service.guardar(entidad);
            return ResponseEntity.status(HttpStatus.CREATED).body(entidadGuardada);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("Error al guardar el parámetro: " + e.getMessage());
        }
    }

    // Actualizar parámetro existente
    @PutMapping("/{id}")
    public ResponseEntity<NominaMotorParametroEntity> actualizar(@PathVariable Integer id, @RequestBody NominaMotorParametroEntity entidad) {
        Optional<NominaMotorParametroEntity> existente = service.obtenerPorId(id);
        if (!existente.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        entidad.setId(id); // Asegura que se actualiza el correcto
        return ResponseEntity.ok(service.guardar(entidad));
    }

    // Eliminar parámetro por ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        Optional<NominaMotorParametroEntity> existente = service.obtenerPorId(id);
        if (!existente.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Obtener UMA vigente
    @GetMapping("/uma")
    public ResponseEntity<NominaMotorParametroEntity> obtenerUMA() {
        Optional<NominaMotorParametroEntity> uma = service.obtenerUMA();
        return uma.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Obtener Salario Mínimo vigente
    @GetMapping("/salario-minimo")
    public ResponseEntity<NominaMotorParametroEntity> obtenerSalarioMinimo() {
        Optional<NominaMotorParametroEntity> sm = service.obtenerSalarioMinimo();
        return sm.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}

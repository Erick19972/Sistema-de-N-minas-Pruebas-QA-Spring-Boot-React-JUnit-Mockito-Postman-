package rh.api.sistema.configuracion.nomina_motor_config_ISR;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import rh.core.persistence.model.NominaMotorConfigISREntity;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina-isr")
public class NominaMotorConfigISRController {

    @Autowired
    private NominaMotorConfigISRService service;

    @PostMapping
    public ResponseEntity<NominaMotorConfigISREntity> create(@RequestBody NominaMotorConfigISREntity entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(entity));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NominaMotorConfigISREntity> update(@PathVariable Integer id,
            @RequestBody NominaMotorConfigISREntity entity) {
        if (!service.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        entity.setId(id);
        return ResponseEntity.ok(service.save(entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}")
    public ResponseEntity<NominaMotorConfigISREntity> getById(@PathVariable Integer id) {
        return ResponseEntity.ok().body(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<NominaMotorConfigISREntity>> obtenerConfiguracionISR(
            @RequestParam(required = false) Integer anio,
            @RequestParam(name = "tipo-tabla", required = false) Integer tipoTabla) {

        List<NominaMotorConfigISREntity> resultados;

        if (anio != null && tipoTabla != null) {
            resultados = service.findByAnioAndTipoTabla(anio, tipoTabla);
        } else {
            resultados = service.findAll(); // Solo si deseas permitirlo
        }

        return resultados.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(resultados);
    }

}

package rh.api.sistema.configuracion.nomina_motor_conceptos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.MotorNominaPercepcionEntity;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina-motor/conceptos")
public class ConceptosController {

    @Autowired
    ConceptosService conceptosService;

    @PostMapping("")
    public ResponseEntity<MotorNominaPercepcionEntity> crearConcepto(@RequestBody MotorNominaPercepcionEntity request) {

        return ResponseEntity.ok(conceptosService.createConcepto(request));

    }

    @GetMapping("/{id}")
    public ResponseEntity<MotorNominaPercepcionEntity> getConceptByID(@PathVariable Long id) {

        return ResponseEntity.ok(conceptosService.getConceptById(id));

    }

    @GetMapping("")
    public ResponseEntity<Page<MotorNominaPercepcionEntity>> getConcepts(
            @RequestParam(required = false) String cveFederal,
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) String cveEstatal,
            @RequestParam(required = false) String tipoConcepto,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Integer size) {

        Pageable pageable = null;

        if (page != null && size != null) {
            pageable = PageRequest.of(page, size);
        }

        return ResponseEntity.ok(
                conceptosService.getConceptByFilter(cveFederal, cveEstatal, descripcion, tipoConcepto, tipo, pageable));
    }

    @GetMapping("/por-oficio")
    public List<MotorNominaPercepcionEntity> findAllByTipoNotVariable(
            @RequestParam(required = false) String claveFederal,
            @RequestParam(required = false) String claveEstatal,
            @RequestParam(required = false) String descripcion) {
        return conceptosService.findAllByTipoNotVariable("TABULAR", claveFederal, claveEstatal, descripcion);
    }

    @PutMapping("")
    public ResponseEntity<MotorNominaPercepcionEntity> actualizarConcepto(
            @RequestBody MotorNominaPercepcionEntity request) {

        return ResponseEntity.ok(conceptosService.updateConcepto(request));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarConcepto(@PathVariable Long id) {
        try {
            conceptosService.eliminarConcepto(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

}

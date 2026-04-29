package rh.api.sistema.configuracion.supervisiones;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import rh.core.persistence.model.SupervisionEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/supervision")
public class SupervisionesController {

    @Autowired
    private SupervisionService supervisionService;

    @GetMapping("/obtenerListadoDeSupervisiones")
    public ResponseEntity<?> obtenerListadoDeSupervisiones() throws Exception {
        return ResponseEntity.ok(supervisionService.obtenerListadoDeSupervisiones());
    }

    @GetMapping("/obtenerSupervisionPorId/{id}")
    public ResponseEntity<?> obtenerSupervisionPorId(@PathVariable Long id) throws Exception {
//        return ResponseEntity.ok(supervisionService.obtenerSupervisionPorId(id));
        return supervisionService.obtenerSupervisionPorId(id);
    }

    @PostMapping("/guardarSupervision")
    @ResponseStatus(HttpStatus.CREATED)
    public void guardar(@RequestBody SupervisionEntity supervision) throws Exception {
        supervisionService.guardarSupervision(supervision);
    }
    
    @GetMapping("/obtenerSupervisionPorRegionId/{id}")
    public ResponseEntity<?> obtenerSupervisionPorRegionId(@PathVariable Long id) throws Exception {
//        return ResponseEntity.ok(supervisionService.obtenerSupervisionPorId(id));
        return supervisionService.obtenerSupervisionPorRegionId(id);
    }
}

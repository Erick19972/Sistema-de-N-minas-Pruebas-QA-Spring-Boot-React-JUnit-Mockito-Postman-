package rh.api.sistema.configuracion.evaluacion;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/evaluaciones")
public class EvaluacionController {

    @Autowired
    private EvaluacionService evaluacionService;

    @GetMapping("/obtenerListadoDeEvaluaciones")
    public ResponseEntity<?> obtenerListadoDeNivelMaximoEstudios() throws Exception {
        return ResponseEntity.ok(evaluacionService.obtenerListadoEvaluaciones());
    }

    @GetMapping("/obtenerEvaluacionPorId/{id}")
    public ResponseEntity<?> obtenerEvaluacionPorId(@PathVariable Long id) throws Exception {
        return evaluacionService.obtenerEvaluacionPorId(id);
    }

}

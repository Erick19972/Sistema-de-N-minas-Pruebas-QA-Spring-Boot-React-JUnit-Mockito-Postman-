package rh.api.sistema.configuracion.nivel_maximo_estudios;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nivelMaximoDeEstudios")
public class NivelMaximoEstudiosController {

    @Autowired
    private NivelMaximoEstudiosService nivelMaximoEstudiosService;

    @GetMapping("/obtenerListadoDeNivelMaximoEstudios")
    public ResponseEntity<?> obtenerListadoDeNivelMaximoEstudios() throws Exception {
        return ResponseEntity.ok(nivelMaximoEstudiosService.obtenerListadoDeNivelMaximoEstudios());
    }
    
    public ResponseEntity<?> obtenerNivleMaximoEstudiosPorId(@PathVariable String codigo) throws Exception {
        return nivelMaximoEstudiosService.obtenerNivelMaximoEstudiosPorCodigo(codigo);
    }

}

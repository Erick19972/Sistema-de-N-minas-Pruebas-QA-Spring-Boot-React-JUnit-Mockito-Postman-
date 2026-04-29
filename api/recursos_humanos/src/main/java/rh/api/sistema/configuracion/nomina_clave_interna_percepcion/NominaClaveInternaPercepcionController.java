package rh.api.sistema.configuracion.nomina_clave_interna_percepcion;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.core.persistence.model.NominaClaveInternaPercepcionEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-clave-interna-percepcion")
@Tag(name = "Nomina Clave Interna Percepcion")
@Slf4j
public class NominaClaveInternaPercepcionController {

    @Autowired
    private NominaClaveInternaPercepcionService nominaClaveInternaPercepcionService;

    @GetMapping("/obtenerClaveInternaPercepcionPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener una clave interna percepci\u00f3n por ID")
    public NominaClaveInternaPercepcionEntity obtenerTiposPercecpionPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaClaveInternaPercepcionService.obtenerTiposPercecpionPorId(id);
    }
  
    @GetMapping("/obtenerClaveInternaPercepcion")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de claves internas de percepci\\u00f3n ")
    public List<NominaClaveInternaPercepcionEntity> obtenerClaveInternaPercepcion() throws Exception {
        return nominaClaveInternaPercepcionService.obtenerClaveInternaPercepcion();
    }
  
    @PostMapping("/guardarClaveInternaPercepcion")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar una clave interna percepci\\u00f3n")
    public NominaClaveInternaPercepcionEntity guardarClaveInternaPercepcion(@RequestBody NominaClaveInternaPercepcionEntity request) throws Exception {
        return nominaClaveInternaPercepcionService.guardarClaveInternaPercepcion(request);
    }
 
    @PostMapping("/eliminarClaveInternaPercepcionPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar una clave interna percepci\\u00f3n por ID")
    public boolean eliminarClaveInternaPercepcionPorId(@PathVariable("id")  final Integer id) {
        return nominaClaveInternaPercepcionService.eliminarClaveInternaPercepcionPorId(id);
    }
}

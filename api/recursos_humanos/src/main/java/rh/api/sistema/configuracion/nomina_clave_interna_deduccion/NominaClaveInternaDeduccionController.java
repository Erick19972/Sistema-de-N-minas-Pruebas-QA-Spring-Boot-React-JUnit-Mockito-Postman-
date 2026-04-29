package rh.api.sistema.configuracion.nomina_clave_interna_deduccion;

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
import rh.core.persistence.model.NominaClaveInternaDeduccionEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-clave-interna-deduccion")
@Tag(name = "Nomina Clave Interna Deduccion")
@Slf4j
public class NominaClaveInternaDeduccionController {

    @Autowired
    private NominaClaveInternaDeduccionService nominaClaveInternaDeduccionService;

    @GetMapping("/obtenerClaveInternaDeduccionPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener una clave interna deducci\u00f3n por ID")
    public NominaClaveInternaDeduccionEntity obtenerClaveInternaDeduccionPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaClaveInternaDeduccionService.obtenerClaveInternaDeduccionPorId(id);
    }

    @GetMapping("/obtenerClaveInternaDeduccion")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de claves internas de deducci\\u00f3n ")
    public List<NominaClaveInternaDeduccionEntity> obtenerClaveInternaDeduccion() throws Exception {
        return nominaClaveInternaDeduccionService.obtenerClaveInternaDeduccion();
    }

    @PostMapping("/guardarClaveInternaDeduccion")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar una clave interna deducci\\u00f3n")
    public NominaClaveInternaDeduccionEntity guardarClaveInternaDeduccion(@RequestBody NominaClaveInternaDeduccionEntity request) throws Exception {
        return nominaClaveInternaDeduccionService.guardarClaveInternaDeduccion(request);
    }

    @PostMapping("/eliminarClaveInternaDeduccionPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar una clave interna deducci\\u00f3n por ID")
    public boolean eliminarClaveInternaDeduccionPorId(@PathVariable("id")  final Integer id) {
        return nominaClaveInternaDeduccionService.eliminarClaveInternaDeduccionPorId(id);
    }
}

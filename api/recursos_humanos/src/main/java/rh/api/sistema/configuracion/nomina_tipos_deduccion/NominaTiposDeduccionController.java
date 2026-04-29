package rh.api.sistema.configuracion.nomina_tipos_deduccion;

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
import rh.core.persistence.model.NominaTiposDeduccionEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-tipos-deduccion")
@Tag(name = "Nomina Tipos Deduccion")
@Slf4j
public class NominaTiposDeduccionController {

    @Autowired
    private NominaTiposDeduccionService nominaTiposDeduccionService;

    @GetMapping("/obtenerTiposDeduccionPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo deducci\u00f3n por ID")
    public NominaTiposDeduccionEntity obtenerTiposPercecpionPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaTiposDeduccionService.obtenerTiposPercecpionPorId(id);
    }

    @GetMapping("/obtenerTiposDeduccion")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de deducci\\u00f3n ")
    public List<NominaTiposDeduccionEntity> obtenerTiposDeduccion() throws Exception {
        return nominaTiposDeduccionService.obtenerTiposDeduccion();
    }
 
    @PostMapping("/guardarTiposDeduccion")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo deducci\\u00f3n")
    public NominaTiposDeduccionEntity guardarTiposDeduccion(@RequestBody NominaTiposDeduccionEntity request) throws Exception {
        return nominaTiposDeduccionService.guardarTiposDeduccion(request);
    }
 
    @PostMapping("/eliminarTiposDeduccionPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo deducci\\u00f3n por ID")
    public boolean eliminarTiposDeduccionPorId(@PathVariable("id")  final Integer id) {
        return nominaTiposDeduccionService.eliminarTiposDeduccionPorId(id);
    }
}

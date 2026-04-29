package rh.api.sistema.configuracion.nomina_tipos_percepcion;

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
import rh.core.persistence.model.NominaTiposPercepcionEntity;

@RestController
@RequestMapping("/nomina-tipos-percepcion")
@Tag(name = "Nomina Tipos Percepcion")
@Slf4j
public class NominaTiposPercepcionController {

    @Autowired
    private NominaTiposPercepcionService nominaTiposPercepcionService;

    @GetMapping("/obtenerTiposPercepcionPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo percepci\u00f3n por ID")
    public NominaTiposPercepcionEntity obtenerTiposPercecpionPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaTiposPercepcionService.obtenerTiposPercepionPorId(id);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @GetMapping("/obtenerTiposPercepcion")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de percepci\\u00f3n ")
    public List<NominaTiposPercepcionEntity> obtenerTiposPercepcion() throws Exception {
        return nominaTiposPercepcionService.obtenerTiposPercepcion();
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/guardarTiposPercepcion")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo percepci\\u00f3n")
    public NominaTiposPercepcionEntity guardarTiposPercepcion(@RequestBody NominaTiposPercepcionEntity request) throws Exception {
        return nominaTiposPercepcionService.guardarTiposPercepcion(request);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/eliminarTiposPercepcionPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo percepci\\u00f3n por ID")
    public boolean eliminarTiposPercepcionPorId(@PathVariable("id")  final Integer id) {
        return nominaTiposPercepcionService.eliminarTiposPercepcionPorId(id);
    }
}

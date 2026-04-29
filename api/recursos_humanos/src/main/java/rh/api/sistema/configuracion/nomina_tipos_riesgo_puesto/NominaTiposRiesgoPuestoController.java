package rh.api.sistema.configuracion.nomina_tipos_riesgo_puesto;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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
import rh.core.persistence.model.NominaTiposRiesgoPuestoEntity;

@RestController
@RequestMapping("/nomina-tipos-riesgo-puesto")
@Tag(name = "Nomina Tipos Riesgo Puesto")
@Slf4j
public class NominaTiposRiesgoPuestoController {

    @Autowired
    private NominaTiposRiesgoPuestoService nominaTiposRiesgoPuestoService;

    @GetMapping("/obtenerTiposRiesgoPuestoPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo riesgo puesto por ID")
    public ResponseEntity<?> obtenerTiposRiesgoPuestoPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaTiposRiesgoPuestoService.obtenerTiposRiesgoPuestoPorId(id);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @GetMapping("/obtenerTiposRiesgoPuesto")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de riesgo puesto ")
    public List<NominaTiposRiesgoPuestoEntity> obtenerTiposRiesgoPuesto() throws Exception {
        return nominaTiposRiesgoPuestoService.obtenerTiposRiesgoPuesto();
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/guardarTiposRiesgoPuesto")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo riesgo puesto")
    public NominaTiposRiesgoPuestoEntity guardarTiposRiesgoPuesto(@RequestBody NominaTiposRiesgoPuestoEntity request) throws Exception {
        return nominaTiposRiesgoPuestoService.guardarTiposRiesgoPuesto(request);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/eliminarTiposRiesgoPuestoPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo riesgo puesto por ID")
    public boolean eliminarTiposRiesgoPuestoPorId(@PathVariable("id")  final Integer id) {
        return nominaTiposRiesgoPuestoService.eliminarTiposRiesgoPuestoPorId(id);
    }
}

package rh.api.sistema.configuracion.nomina_tipos_regimen;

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
import rh.core.persistence.model.NominaTiposRegimenEntity;

@RestController
@RequestMapping("/nomina-tipos-regimen")
@Tag(name = "Nomina Tipos Régimen")
@Slf4j
public class NominaTiposRegimenController {

    @Autowired
    private NominaTiposRegimenService nominaTiposRegimenService;

    @GetMapping("/obtenerTiposRegimenPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo régimen por ID")
    public ResponseEntity<?> obtenerTiposRegimenPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaTiposRegimenService.obtenerTiposRegimenPorId(id);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @GetMapping("/obtenerTiposRegimen")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de régimen ")
    public List<NominaTiposRegimenEntity> obtenerTiposRegimen() throws Exception {
        return nominaTiposRegimenService.obtenerTiposRegimen();
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/guardarTiposRegimen")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo régimen")
    public NominaTiposRegimenEntity guardarTiposRegimen(@RequestBody NominaTiposRegimenEntity request) throws Exception {
        return nominaTiposRegimenService.guardarTiposRegimen(request);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/eliminarTiposRegimenPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo régimen por ID")
    public boolean eliminarTiposRegimenPorId(@PathVariable("id")  final Integer id) {
        return nominaTiposRegimenService.eliminarTiposRegimenPorId(id);
    }
}

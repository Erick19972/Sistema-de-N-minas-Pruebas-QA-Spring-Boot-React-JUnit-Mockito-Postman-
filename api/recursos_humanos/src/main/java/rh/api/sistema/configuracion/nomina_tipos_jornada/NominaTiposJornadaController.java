package rh.api.sistema.configuracion.nomina_tipos_jornada;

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
import rh.core.persistence.model.NominaTiposJornadaEntity;

@RestController
@RequestMapping("/nomina-tipos-jornada")
@Tag(name = "Nomina Tipos Jornada")
@Slf4j
public class NominaTiposJornadaController {

    @Autowired
    private NominaTiposJornadaService nominaTiposJornadaService;

    @GetMapping("/obtenerTiposJornadaPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo Jornada por ID")
    public ResponseEntity<?> obtenerTiposJornadaPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaTiposJornadaService.obtenerTiposJornadaPorId(id);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @GetMapping("/obtenerTiposJornada")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de Jornada ")
    public List<NominaTiposJornadaEntity> obtenerTiposJornada() throws Exception {
        return nominaTiposJornadaService.obtenerTiposJornada();
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/guardarTiposJornada")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo Jornada")
    public NominaTiposJornadaEntity guardarTiposJornada(@RequestBody NominaTiposJornadaEntity request) throws Exception {
        return nominaTiposJornadaService.guardarTiposJornada(request);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/eliminarTiposJornadaPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo Jornada por ID")
    public boolean eliminarTiposJornadaPorId(@PathVariable("id")  final Integer id) {
        return nominaTiposJornadaService.eliminarTiposJornadaPorId(id);
    }
}

package rh.api.sistema.configuracion.nomina_tipos_hora;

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
import rh.core.persistence.model.NominaTiposHoraEntity;

@RestController
@RequestMapping("/nomina-tipos-hora")
@Tag(name = "Nomina Tipos Hora")
@Slf4j
public class NominaTiposHoraController {

    @Autowired
    private NominaTiposHoraService nominaTiposHoraService;

    @GetMapping("/obtenerTiposHoraPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo Hora por ID")
    public ResponseEntity<?> obtenerTiposPercecpionPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaTiposHoraService.obtenerTiposHoraPorId(id);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @GetMapping("/obtenerTiposHora")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de hora ")
    public List<NominaTiposHoraEntity> obtenerTiposHora() throws Exception {
        return nominaTiposHoraService.obtenerTiposHora();
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/guardarTiposHora")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo hora")
    public NominaTiposHoraEntity guardarTiposHora(@RequestBody NominaTiposHoraEntity request) throws Exception {
        return nominaTiposHoraService.guardarTiposHora(request);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/eliminarTiposHoraPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo Hora por ID")
    public boolean eliminarTiposHoraPorId(@PathVariable("id")  final Integer id) {
        return nominaTiposHoraService.eliminarTiposHoraPorId(id);
    }
}

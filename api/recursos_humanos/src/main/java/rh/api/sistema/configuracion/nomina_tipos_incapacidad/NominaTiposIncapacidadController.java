package rh.api.sistema.configuracion.nomina_tipos_incapacidad;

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
import rh.core.persistence.model.NominaTiposIncapacidadEntity;

@RestController
@RequestMapping("/nomina-tipos-incapacidad")
@Tag(name = "Nomina Tipos Incapacidad")
@Slf4j
public class NominaTiposIncapacidadController {

    @Autowired
    private NominaTiposIncapacidadService nominaTiposIncapacidadService;

    @GetMapping("/obtenerTiposIncapacidadPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo incapacidad por ID")
    public NominaTiposIncapacidadEntity obtenerTiposIncapacidadPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaTiposIncapacidadService.obtenerTiposIncapacidadPorId(id);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @GetMapping("/obtenerTiposIncapacidad")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de incapacidad ")
    public List<NominaTiposIncapacidadEntity> obtenerTiposIncapacidad() throws Exception {
        return nominaTiposIncapacidadService.obtenerTiposIncapacidad();
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/guardarTiposIncapacidad")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo incapacidad")
    public NominaTiposIncapacidadEntity guardarTiposIncapacidad(@RequestBody NominaTiposIncapacidadEntity request) throws Exception {
        return nominaTiposIncapacidadService.guardarTiposIncapacidad(request);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/eliminarTiposIncapacidadPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo incapacidad por ID")
    public boolean eliminarTiposIncapacidadPorId(@PathVariable("id")  final Integer id) {
        return nominaTiposIncapacidadService.eliminarTiposIncapacidadPorId(id);
    }
}

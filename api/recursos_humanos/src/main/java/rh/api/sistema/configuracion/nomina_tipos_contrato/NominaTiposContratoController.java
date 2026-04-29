package rh.api.sistema.configuracion.nomina_tipos_contrato;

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
import rh.core.persistence.model.NominaTiposContratoEntity;

@RestController
@RequestMapping("/nomina-tipos-contrato")
@Tag(name = "Nomina Tipos Contrato")
@Slf4j
public class NominaTiposContratoController {

    @Autowired
    private NominaTiposContratoService nominaTiposContratoService;

    @GetMapping("/obtenerTiposContratoPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un tipo contrato por ID")
    public NominaTiposContratoEntity obtenerTiposPercecpionPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaTiposContratoService.obtenerTiposContratoPorId(id);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @GetMapping("/obtenerTiposContrato")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de tipo de contrato ")
    public List<NominaTiposContratoEntity> obtenerTiposContrato() throws Exception {
        return nominaTiposContratoService.obtenerTiposContrato();
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/guardarTiposContrato")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un tipo contrato")
    public NominaTiposContratoEntity guardarTiposContrato(@RequestBody NominaTiposContratoEntity request) throws Exception {
        return nominaTiposContratoService.guardarTiposContrato(request);
    }

    @CrossOrigin(origins = "https://localhost:3000")
    @PostMapping("/eliminarTiposContratoPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un tipo contrato por ID")
    public boolean eliminarTiposContratoPorId(@PathVariable("id")  final Integer id) {
        return nominaTiposContratoService.eliminarTiposContratoPorId(id);
    }
}

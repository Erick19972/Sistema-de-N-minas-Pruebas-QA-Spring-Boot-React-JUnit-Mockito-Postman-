package rh.api.sistema.configuracion.nomina_concepto_deducciones;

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
import rh.core.persistence.model.NominaConceptoDeduccionesEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-concepto-deducciones")
@Tag(name = "Nomina Concepto Deducciones")
@Slf4j
public class NominaConceptoDeduccionesController {

    @Autowired
    private NominaConceptoDeduccionesService nominaConceptoDeduccionesService;

    @GetMapping("/obtenerConceptoDeduccionesPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un concepto de deducci\u00f3n por ID")
    public NominaConceptoDeduccionesEntity obtenerTiposPercecpionPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaConceptoDeduccionesService.obtenerTiposPercecpionPorId(id);
    }
 
    @GetMapping("/obtenerConceptoDeducciones")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de concepto de deducci\\u00f3n ")
    public List<NominaConceptoDeduccionesEntity> obtenerConceptoDeducciones() throws Exception {
        return nominaConceptoDeduccionesService.obtenerConceptoDeducciones();
    }
  
    @PostMapping("/guardarConceptoDeducciones")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un concepto de deducci\\u00f3n")
    public NominaConceptoDeduccionesEntity guardarConceptoDeducciones(@RequestBody NominaConceptoDeduccionesEntity request) throws Exception {
        return nominaConceptoDeduccionesService.guardarConceptoDeducciones(request);
    }
 
    @PostMapping("/eliminarConceptoDeduccionesPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un concepto de deducci\\u00f3n por ID")
    public boolean eliminarConceptoDeduccionesPorId(@PathVariable("id")  final Integer id) {
        return nominaConceptoDeduccionesService.eliminarConceptoDeduccionesPorId(id);
    }
}

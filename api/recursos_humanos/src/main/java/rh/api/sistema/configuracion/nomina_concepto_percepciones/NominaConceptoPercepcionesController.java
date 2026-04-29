package rh.api.sistema.configuracion.nomina_concepto_percepciones;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.fup.interfaces.EmpleadoFupDTO;
import rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces.PercepcionesTabuladorBaseConPlanDTO;
import rh.core.persistence.model.NominaConceptoPercepcionesEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-concepto-percepciones")
@Tag(name = "Nomina Concepto Percepciones")
@Slf4j
public class NominaConceptoPercepcionesController {

    @Autowired
    private NominaConceptoPercepcionesService nominaConceptoPercepcionesService;

    @GetMapping("/obtenerConceptoPercepcionesPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener un concepto de percepci\u00f3n por ID")
    public NominaConceptoPercepcionesEntity obtenerTiposPercecpionPorId(@PathVariable("id")  final Integer id) throws Exception {
        return nominaConceptoPercepcionesService.obtenerTiposPercecpionPorId(id);
    }

    @GetMapping("/obtenerConceptoPercepciones")
    @Operation(summary = "Operaci\u00f3n para obtener una lista de concepto de percepci\\u00f3n ")
    public List<NominaConceptoPercepcionesEntity> obtenerConceptoPercepciones() throws Exception {
        return nominaConceptoPercepcionesService.obtenerConceptoPercepciones();
    }

    @PostMapping("/guardarConceptoPercepciones")
    @Operation(summary = "Operaci\u00f3n para guardar o modificar un concepto de percepci\\u00f3n")
    public NominaConceptoPercepcionesEntity guardarConceptoPercepciones(@RequestBody NominaConceptoPercepcionesEntity request) throws Exception {
        return nominaConceptoPercepcionesService.guardarConceptoPercepciones(request);
    }

    @PostMapping("/eliminarConceptoPercepcionesPorId/{id}")
    @Operation(summary = "Operaci\u00f3n para eliminar un concepto de percepci\\u00f3n por ID")
    public boolean eliminarConceptoPercepcionesPorId(@PathVariable("id")  final Integer id) {
        return nominaConceptoPercepcionesService.eliminarConceptoPercepcionesPorId(id);
    }


    @GetMapping("/obtenerDetallesDePercepcionesPorFiltro")
    @Operation(summary = "Operaci\u00f3n para obtener datos de Percepciones por Filtro")
    public ResponseEntity<List<PercepcionesTabuladorBaseConPlanDTO>> listarPercepcionesPorFiltro(
        @RequestParam Optional<String> cat_name, 
        @RequestParam Optional<String>  cve_fed,
        @RequestParam Optional<String>  puesto_name) {

        String paramCat = cat_name.orElse(null);
        String paramCve = cve_fed.orElse(null);
        String paramPuesto = puesto_name.orElse(null);

        List<PercepcionesTabuladorBaseConPlanDTO> datosPercepciones = 
                        nominaConceptoPercepcionesService.listarPercepcionesPorFiltro(paramCat, paramCve, paramPuesto);
        if (datosPercepciones.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(datosPercepciones);
    }

}

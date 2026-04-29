package rh.api.sistema.configuracion.nomina_origen_recurso;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.NominaOrigenRecursoEntity;

import java.util.List;


@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-origen-recurso")
@Tag(name = "Nomina Origen Recurso")
@Slf4j
public class NominaOrigenRecursoController {

    @Autowired
    private NominaOrigienRecursoService nominaOrigienRecursoService;

    @PostMapping("/guardar-nomina-origen-recurso")
    @Operation(summary = "Operaci\u00f3n para guardar o actualizar un origen recurso")
    public NominaOrigenRecursoEntity guardarNominaBancos(@RequestBody NominaOrigenRecursoEntity request) throws Exception{
        return nominaOrigienRecursoService.guardarNominaOrigenRecursos(request);
    }

    @PostMapping("/actualizar-nomina-origen-recurso")
    @Operation(summary = "Operación para actualizar origen recurso")
    public NominaOrigenRecursoEntity actualizarNominaBancos(@RequestBody NominaOrigenRecursoEntity request)throws Exception{
        return nominaOrigienRecursoService.actualizarNominaOrigenRecurso(request);
    }

    @GetMapping("/obtener/lista-nomina-origen-recurso")
    @Operation(summary = "Operación para obtener una lista de los origen recurso")
    public List<NominaOrigenRecursoEntity> obtenerNominaBancos()throws Exception{
        return nominaOrigienRecursoService.obtenerNominaOrigenRecurso();
    }

    @GetMapping("/obtener/obtener-nomina-origen-recurso/{id}")
    @Operation(summary = "Operación para obtener nomina origen recurso")
    public ResponseEntity<?> obtenerNominaBanco(@PathVariable Integer id) throws Exception{
        return nominaOrigienRecursoService.obtenerNominaOrigenRecurso(id);
    }

    @PostMapping("/eliminar/eliminar-nomina-origen-recurso/{id}")
    @Operation(summary = "Operación eliminar un tipo de origen recurso")
    public ResponseEntity<?> eliminarNominaBanco(@PathVariable Integer id){
        return nominaOrigienRecursoService.eliminarOrigenRecurso(id);
    }
}

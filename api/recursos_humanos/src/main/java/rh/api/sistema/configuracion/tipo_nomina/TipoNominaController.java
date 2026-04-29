package rh.api.sistema.configuracion.tipo_nomina;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.TipoNominaEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") // Aplica CORS a todas las rutas dentro de este controlador
@RestController
@RequestMapping("/api/nomina/tipo-nomina")
@Tag(name = "Tipo Nomina")
public class TipoNominaController {
/* 
    @Autowired
    private TipoNominaService nominaService;

    @PostMapping("/guardar-tipo-nomina")
    @Operation(summary = "Operaci\u00f3n para guardar o actualizar un tipo de nomina")
    public TipoNominaEntity guardarTipoNomina(@RequestBody TipoNominaEntity request) throws Exception{
        return nominaService.guardarTipoNomina(request);
    }

    @PostMapping("/actualizar-tipo-nomina")
    @Operation(summary = "Operación para actualizar un tipo de nomina")
    public TipoNominaEntity actualizarTipoMovimiento(@RequestBody TipoNominaEntity request)throws Exception{
        return nominaService.actualizarTipoNomina(request);
    }

    @GetMapping("/obtener/lista-nomina")
    @Operation(summary = "Operación para obtener una lista de tipos de nomina")
    public List<TipoNominaEntity> obtenerTiposNomina()throws Exception{
        return nominaService.obtenerTiposNomina();
    }

    @GetMapping("/obtener/obtener-tipo-nomina/{id}")
    @Operation(summary = "Operación para obtener un tipo de nomina")
    public ResponseEntity<?> obtenerTipoNomina(@PathVariable Integer id) throws Exception{
        return nominaService.obtenerTipoNomina(id);
    }

    @PostMapping("/eliminar/eliminar-tipo-nomina/{id}")
    @Operation(summary = "Operación eliminar un tipo de nomina")
    public ResponseEntity<?> eliminarTipoNomina(@PathVariable Integer id){
        return nominaService.elimiarTipoNomina(id);
    }
        */
}

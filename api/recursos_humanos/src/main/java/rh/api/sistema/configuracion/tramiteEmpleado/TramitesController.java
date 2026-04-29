package rh.api.sistema.configuracion.tramiteEmpleado;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.NominaMotorCapitalHumanoEntity;
import rh.core.persistence.model.NominaMotorPlazaEntity;
import rh.core.persistence.model.TramiteEmpleadoEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}") // Aplica CORS a todas las rutas dentro de este controlador
@RestController
@RequestMapping("/api/tramites")
@Tag(name = "Tramites")
public class TramitesController {

    @Autowired
    private TramiteEmpleadoService tramiteEmpleadoService;

    /**
     * Funcion para obtener tramites, con o sin filtros
     * Ejemplo:
     *      *  /tramites?folio=ABC123
     *      *  /tramites?rfc=OISR67&estatus=ABI
     *      *  /tramites?tipoTramite=2&nombre=Juan
     * @param folio
     * @param tipoTramite
     * @param rfc
     * @param nombre
     * @param estatus
     * @return
     */
    @GetMapping
    public ResponseEntity<List<TramiteFiltroDTO>> listarTramites(
            @RequestParam(value = "folio",        required = false) String folio,
            @RequestParam(value = "tipoTramite",  required = false) Integer tipoTramite,
            @RequestParam(value = "rfc",          required = false) String rfc,
            @RequestParam(value = "nombre",       required = false) String nombre,
            @RequestParam(value = "estatus",      required = false) String estatus
    ) {
        List<TramiteFiltroDTO> resultados =
        tramiteEmpleadoService.obtenerTramitesFiltrados(folio, tipoTramite, rfc, nombre, estatus);
        return ResponseEntity.ok(resultados);
    }

    @GetMapping("/empleado/{empleadoId}/tramite/{tramiteId}/plaza-nominas")
    public ResponseEntity<NominaMotorPlazaEntity> getPlazaNominaPorTramite( @PathVariable final Integer empleadoId,
                                                                            @PathVariable final Integer tramiteId ){
        return ResponseEntity.ok(tramiteEmpleadoService.getPlazaNominaPorTramite(empleadoId,tramiteId));
    }

    @GetMapping("/empleado/{empleadoId}/tramite/{tramiteId}/plaza-capital-humano")
    public ResponseEntity<NominaMotorCapitalHumanoEntity> getPlazaCapitalHumanoPorTramite(@PathVariable final Integer empleadoId,
                                                                                          @PathVariable final Integer tramiteId ){
        return ResponseEntity.ok(tramiteEmpleadoService.getPlazaCapitalHumanoPorTramite(empleadoId,tramiteId));
    }

    @PutMapping("/estatus")
    public ResponseEntity<TramiteEmpleadoEntity>  actualizaEstatusTramite( @RequestBody CambiaEstatusTramiteRequest request ){

        return ResponseEntity.ok(tramiteEmpleadoService.actualizaEstatusTramite( request ));

    }

    @PutMapping("/plaza")
    public ResponseEntity<TramiteEmpleadoEntity>  actualizaPlazaTramite( @RequestBody AsignaPlazaTramiteRequest request ){
        return ResponseEntity.ok(tramiteEmpleadoService.actualizaPlazaTramite( request ));
    }

    @PostMapping("")
    public ResponseEntity<TramiteEmpleadoEntity> guardarTramite(@RequestBody TramiteRequest request ){

        return tramiteEmpleadoService.guardarTramite( request );

    }

}

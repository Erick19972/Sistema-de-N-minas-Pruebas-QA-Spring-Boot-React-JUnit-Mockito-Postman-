package rh.api.sistema.configuracion.capital_humano;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import rh.api.sistema.configuracion.capital_humano.interfaces.CapitalHumanoEmpleadoResponse;
import rh.api.sistema.configuracion.capital_humano.interfaces.EmpleadoCapitalHumanoPlazaData;
import rh.api.sistema.configuracion.capital_humano.interfaces.HistorialCapitalHumanoPlazaResponse;

import rh.api.sistema.configuracion.nomina_motor_utilerias.NominaMotorUtileriasService;
import rh.core.persistence.model.EstatusPlazaEntity;
import rh.core.persistence.model.NominaMotorCapitalHumanoEntity;
import rh.core.persistence.repository.EmpleadoRepository;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina/capital-humano/plazas")
@Tag(name = "CapitalHumanoPlazasCatalogo")
public class CapitalHumanoPlazasController {

    @Autowired
    private NominaMotorUtileriasService nominaMotorUtileriasService;

    @Autowired
    private CapitalHumanoPlazasService plazasService;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @GetMapping("")
    @Operation(summary = "Obtener plazas filtradas por estatusId, centro-trabajo, puesto , clave-fed o tipo-plaza")
    public Page<?> listaPlazas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(name = "estatusId", required = false) Optional<Integer> estatusId,
        //    @RequestParam(name = "centro-trabajo", required = false) String claveCct,
        //    @RequestParam(name = "puesto", required = false) String puestoName,
            @RequestParam(name = "rfc", required = false) String rfc,
            @RequestParam(name = "clave-fed", required = false) String claveFed,
            @RequestParam(name = "tipo-plaza", required = false) String tipoPlaza) {

        /*if (claveCct != null && !claveCct.isBlank()) {
            return plazasService.getListaPlazasPorCentroTrabajo(page, size, claveCct);
        }
*/
        if (estatusId.isPresent() && estatusId.get() != 0) {
            return plazasService.getListaPlazasFiltro(page, size, estatusId.get());
        }
/* 
        if (puestoName != null && !puestoName.isBlank()) {
            return plazasService.getListaPlazasPorPuesto(page, size, puestoName);
        }*/
        if (rfc != null && !rfc.isBlank()) {
            return plazasService.getListaPlazasByRfc(page, size, rfc);
        }

        if (claveFed != null && !claveFed.isBlank()) {
            return plazasService.getListaPlazasPorClaveFederal(page, size, claveFed);
            
        }

       /*  // 5) Si llega tipo-plaza → filtrar por tipo de plaza
        if (tipoPlaza != null && !tipoPlaza.isBlank()) {
            return plazasService.getListaPlazasPorTipo(page, size, tipoPlaza);
        }*/

        return plazasService.getListaPlazas(page, size);
    }

    @GetMapping("/{idPlaza}")
    @Operation(summary = "Obtener plaza por ID", description = "Devuelve la plaza asignada según su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "La plaza obtenida correctamente"),
            @ApiResponse(responseCode = "404", description = "No se encontro plaza para el ID"),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta, ID inválido"),
            @ApiResponse(responseCode = "500", description = "Error interno al obtener plaza por ID")
    })
    public ResponseEntity<?> getPlazaByID(@PathVariable("idPlaza") final Long idPlaza) throws Exception {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(plazasService.getPlazaById(idPlaza));
    }

    @GetMapping("/{idPlaza}/empleados")
    public ResponseEntity<CapitalHumanoEmpleadoResponse> getEmpleadosByPlazaId(@PathVariable("idPlaza") final Long idPlaza) {
        CapitalHumanoEmpleadoResponse response = plazasService.getEmpleadoPlaza(idPlaza);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/{idPlaza}/empleados/historicos")
    public ResponseEntity<HistorialCapitalHumanoPlazaResponse> getHistoricoEmpleadosByPlazaId(
            @PathVariable("idPlaza") final Long idPlaza) {
        HistorialCapitalHumanoPlazaResponse response = plazasService.getHistorialEmpleadosPlaza(idPlaza);
        return ResponseEntity.ok().body(response);
    }

    
    @PostMapping("/agregarPlaza")
    @Operation(summary = "Operación para guardar una plaza")
    public ResponseEntity<?> agregarPlaza(@RequestBody final NominaMotorCapitalHumanoEntity request) throws Exception {
        return plazasService.agregarNuevaPlaza(request);
    }

    

    @PutMapping("/actualizarPlaza")
    @Operation(summary = "Operación para actualizar los datos de una plaza")
    public ResponseEntity<?> actualizarPlaza(@RequestBody NominaMotorCapitalHumanoEntity request) {
        return plazasService.putPlaza(request);
    }

    
    @PostMapping("/addEmpleadoPlaza")
    @Operation(summary = "Agregar un empleado a la plaza")
    public ResponseEntity<?> addEmpleadoPlaza(@RequestBody EmpleadoCapitalHumanoPlazaData request) {
        return plazasService.addEmpleadoPlaza(request);
    } 

    @GetMapping("/estatus-plaza")
    @Operation(summary = "Obtener todos los estatus de plazas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estatus obtenidos correctamente"),
            @ApiResponse(responseCode = "500", description = "Error interno al obtener estatus")
    })
    public ResponseEntity<List<EstatusPlazaEntity>> getEstatusPlaza() {
        List<EstatusPlazaEntity> lista = plazasService.getAllEstatusPlazas();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(lista);
    } 
/* 
    @PostMapping("/dividir/manual")
    @Operation(summary = "Dividir horas y presupuesto asignando manualmente a cada plaza")
    public ResponseEntity<List<PlazaDividida>> dividirPlazaManual(@RequestBody DividirPlazaManualRequest request) {
        List<PlazaDividida> resultado = plazasService.dividirPlazaManual(request);
        return ResponseEntity.ok(resultado);
    }*/
}

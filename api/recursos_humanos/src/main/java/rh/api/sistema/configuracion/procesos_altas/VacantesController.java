package rh.api.sistema.configuracion.procesos_altas;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.VacantesEntity;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/vacantes")
@Tag(name = "Vacantes", description = "Operaciones relacionadas con la gestión de vacantes")
public class VacantesController {

    private final VacantesService thVacantesService;

    public VacantesController(VacantesService thVacantesService) {
        this.thVacantesService = thVacantesService;
    }

    /**
     * Obtiene todas las vacantes con estatus 'Abierta'.
     *
     * @return Lista de vacantes con estatus "Abierta" o mensaje si no hay vacantes disponibles.
     */
    @Operation(summary = "Obtener vacantes abiertas", description = "Devuelve una lista de vacantes con estatus 'Abierta'.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de vacantes obtenida correctamente"),
            @ApiResponse(responseCode = "404", description = "No hay vacantes abiertas disponibles"),
            @ApiResponse(responseCode = "500", description = "Error interno al obtener vacantes abiertas")
    })
    @GetMapping("/abiertas")
    public ResponseEntity<?> getVacantesAbiertas() {
        return thVacantesService.getVacantesAbiertas();
    }

    /**
     * Actualiza una vacante por clave federal.
     * Se asigna el RFC del empleado, cambia el estado del trámite a 1,
     * actualiza el estatus a "En proceso" y se asigna el tipo de personal.
     *
     * @param claveFederal Clave federal de la vacante a actualizar.
     * @param request Objeto que contiene el RFC y tipo de personal.
     * @return Mensaje de éxito o error.
     */
    @Operation(summary = "Actualizar vacante", description = "Actualiza una vacante existente asignándole un RFC y un tipo de personal.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vacante actualizada correctamente"),
            @ApiResponse(responseCode = "404", description = "No se encontró una vacante con la clave federal proporcionada"),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta, datos inválidos"),
            @ApiResponse(responseCode = "500", description = "Error interno al actualizar la vacante")
    })
    @PutMapping("/actualizar/{claveFederal}")
    public ResponseEntity<?> updateVacanteByClaveFederal(
            @Parameter(description = "Clave federal de la vacante a actualizar", required = true)
            @PathVariable String claveFederal,

            @RequestBody UpdateVacanteRequest request) {
        return thVacantesService.updateVacanteByClaveFederal(claveFederal, request.getRfc(), request.getTipoPersonal());
    }

    /**
     * Obtiene las vacantes asignadas a un empleado según su RFC.
     *
     * @param rfc RFC del empleado.
     * @return Lista de vacantes asociadas al RFC o mensaje de error.
     */
    @Operation(summary = "Obtener vacantes por RFC", description = "Devuelve una lista de vacantes asignadas a un empleado según su RFC.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de vacantes obtenida correctamente"),
            @ApiResponse(responseCode = "404", description = "No se encontraron vacantes para el RFC"),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta, RFC inválido"),
            @ApiResponse(responseCode = "500", description = "Error interno al obtener vacantes por RFC")
    })
    @GetMapping("/rfc/{rfc}")
    public ResponseEntity<?> getVacanteByRFC(
            @Parameter(description = "RFC del empleado para buscar vacantes", required = true)
            @PathVariable String rfc) {
        return thVacantesService.getVacanteByRFC(rfc);
    }

    /**
     * Obtiene todas las vacantes cuyo estado de trámite es "En proceso".
     *
     * @return Lista de vacantes en trámite o mensaje si no hay vacantes en ese estado.
     */
    @Operation(summary = "Obtener vacantes en proceso", description = "Devuelve una lista de vacantes cuyo estado de trámite es 'En proceso'.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de vacantes obtenida correctamente"),
            @ApiResponse(responseCode = "404", description = "No hay vacantes en proceso"),
            @ApiResponse(responseCode = "500", description = "Error interno al obtener vacantes en proceso")
    })
    @GetMapping("/en-proceso")
    public ResponseEntity<?> getVacantesByEstadoTramite() {
        return thVacantesService.getVacantesByEstadoTramite();
    }


     /**
     * Obtiene todas las vacantes con estatus 'Abierta'.
     *
     * @return Lista de vacantes con estatus "Abierta" o mensaje si no hay vacantes disponibles.
     */
    @Operation(summary = "Obtener vacantes abiertas", description = "Devuelve una lista de vacantes con estatus 'Abierta'.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de vacantes obtenida correctamente"),
            @ApiResponse(responseCode = "404", description = "No hay vacantes disponibles"),
            @ApiResponse(responseCode = "500", description = "Error interno al obtener vacantes")
    })
    @GetMapping("")
    public ResponseEntity<?> getVacantes(@RequestParam Optional<String> estatus) {

        String paramValue = estatus.orElse("");
        if(paramValue != null && !paramValue.isEmpty()){
            return thVacantesService.getVacantesByEstatus(paramValue);
        } else {
            return thVacantesService.getVacantesAll();
        }
        
    }

    /**
     * Obtiene las vacantes asignadas a un empleado según su ID.
     *
     * @param id ID del registro.
     * @return vacante asociadas al ID o mensaje de error.
     */
    @Operation(summary = "Obtener vacantes por ID", description = "Devuelve la vacantes asignada a un empleado según su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "La vacante obtenida correctamente"),
            @ApiResponse(responseCode = "404", description = "No se encontraron vacantes para el ID"),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta, ID inválido"),
            @ApiResponse(responseCode = "500", description = "Error interno al obtener vacantes por ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getVacanteByID(@PathVariable("id")  final Integer id) {
        return thVacantesService.getVacanteByID(id);
    }

}

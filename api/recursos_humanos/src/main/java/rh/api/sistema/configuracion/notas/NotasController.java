package rh.api.sistema.configuracion.notas;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.NotaEntity;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/notas")
@Tag(name = "Notas")
@Slf4j
public class NotasController {

    @Autowired
    private NotasService notasService;

    /**
     * Crea una nueva nota asociada a un trámite de empleado.
     *
     * @param notaEntity objeto de tipo NotaEntity con los datos necesarios
     * @return nota guardada o error si falla
     */
    @PostMapping
    @Operation(summary = "Crear una nueva nota")
    public ResponseEntity<?> crearNota(@RequestBody NotaEntity notaEntity) {
        return notasService.crearNota(notaEntity);
    }

    /**
     * Actualiza una nota existente por su ID.
     *
     * @param notaEntity nota con el ID y los campos a modificar
     * @return ResponseEntity con resultado de la operación
     */
    @PutMapping
    @Operation(summary = "Actualizar una nota existente")
    public ResponseEntity<?> actualizarNota(@RequestBody NotaEntity notaEntity) {
        return notasService.actualizarNota(notaEntity);
    }

    /**
     * Obtiene lista de notas filtradas por trámite y tipo de nota.
     *
     * @param empleadoId ID del empleado (no usado, futuro control)
     * @param tramiteEmpleadoId ID del trámite asociado a las notas
     * @param tipoNotaId tipo de nota a filtrar
     * @return lista de notas o mensaje si no hay
     */
    @GetMapping("/empleado/{empleadoId}/tramite_id/{tramiteEmpleadoId}/tipo_nota/{tipoNotaId}")
    @Operation(summary = "Obtener lista de notas filtradas por trámite y tipo de nota")
    public ResponseEntity<?> obtenerNotasFiltradas(
            @PathVariable Integer empleadoId,
            @PathVariable Integer tramiteEmpleadoId,
            @PathVariable Integer tipoNotaId) {
        try {
            List<NotaEntity> notas = notasService.obtenerNotasPorTramiteYTipo(tramiteEmpleadoId, tipoNotaId);

            if (notas == null || notas.isEmpty()) {
                return ResponseEntity.status(404)
                        .body(Map.of("mensaje", "No se encontraron notas con los criterios especificados."));
            }

            return ResponseEntity.ok(notas);
        } catch (Exception e) {
            log.error("Error en obtenerNotasFiltradas: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Error al obtener las notas."));
        }
    }

    /**
     * Elimina una nota por su ID.
     *
     * @param notaId ID de la nota
     * @return mensaje de eliminación exitosa o error si no existe
     */
    @DeleteMapping("/{notaId}")
    @Operation(summary = "Eliminar una nota por su ID")
    public ResponseEntity<?> eliminarNota(@PathVariable Integer notaId) {
        return notasService.eliminarNota(notaId);
    }

    /**
     * Obtiene lista de notas filtradas por trámite, tipo de nota y estado de revisión.
     *
     * @param empleadoId ID del empleado (no se usa aún, puede servir para auditoría)
     * @param tramiteEmpleadoId ID del trámite
     * @param tipoNotaId ID del tipo de nota
     * @param revisado estado de revisión (true o false)
     * @return lista filtrada o mensaje si no hay resultados
     */
    @GetMapping("/empleado/{empleadoId}/tramite_id/{tramiteEmpleadoId}/tipo_nota/{tipoNotaId}/filtrado")
    @Operation(summary = "Obtener lista de notas filtradas por tipo, trámite y revisión")
    public ResponseEntity<?> obtenerNotasFiltradasPorRevision(
            @PathVariable Integer empleadoId,
            @PathVariable Integer tramiteEmpleadoId,
            @PathVariable Integer tipoNotaId,
            @RequestParam(name = "revisado") Boolean revisado) {

        return notasService.obtenerNotasPorTramiteTipoYRevisado(tramiteEmpleadoId, tipoNotaId, revisado);
    }

    @GetMapping("/empleado/{empleadoId}/job_id/{jobId}/tipo_nota/{tipoNotaId}")
    @Operation(summary = "Obtener lista de notas filtradas por tipo, trámite y revisión")
    public ResponseEntity<?> obtenerNotasPorEmpleadoAndJobId(
            @PathVariable Integer empleadoId,
            @PathVariable String jobId,
            @PathVariable Integer tipoNotaId) {

        return ResponseEntity.ok().body(notasService.obtenerNotasPorEmpleadoYJobId(empleadoId, jobId, tipoNotaId));
    }

    @GetMapping("/job_id/{jobId}/tipo_nota/{tipoNotaId}")
    @Operation(summary = "Obtener lista de notas filtradas por tipo, trámite y revisión")
    public ResponseEntity<?> obtenerNotasPorJobId(
            @PathVariable String jobId,
            @PathVariable Integer tipoNotaId) {

        return ResponseEntity.ok().body( notasService.obtenerNotasPorJobId( jobId, tipoNotaId));
    }

}
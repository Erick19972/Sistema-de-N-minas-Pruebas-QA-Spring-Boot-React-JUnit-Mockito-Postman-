package rh.api.sistema.configuracion.asistencias;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.asistencias.DTOs.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/asistencias")
@Tag(name = "Asistencias")
@Slf4j
public class AsistenciasController {

    @Autowired
    private AsistenciasService asistenciasService;

    @PostMapping(value = "/dias-festivos")
    @Operation(summary = "Crear día festivo (JSON)")
    public ResponseEntity<?> crearDiaFestivo(@Valid @RequestBody DiasFestivoRequest body) {
        return asistenciasService.crearDiaFestivo(body);
    }

    @GetMapping(value = "/dias-festivos")
    @Operation(summary = "Listar días festivos (con filtros opcionales de fecha)")
    public ResponseEntity<?> listarDiasFestivos(
            @RequestParam(value = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(value = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return asistenciasService.listarDiasFestivos(desde, hasta);
    }

    @GetMapping(value = "/dias-festivos/{id}")
    @Operation(summary = "Obtener día festivo por ID")
    public ResponseEntity<?> obtenerDiaFestivoPorId(@PathVariable Integer id) {
        return asistenciasService.obtenerDiaFestivoPorId(id);
    }

    @PutMapping(value = "/dias-festivos/{id}")
    @Operation(summary = "Actualizar día festivo (JSON)")
    public ResponseEntity<?> actualizarDiaFestivo(@PathVariable Integer id,
            @Valid @RequestBody DiasFestivoRequest body) {
        return asistenciasService.actualizarDiaFestivo(id, body);
    }

    @DeleteMapping(value = "/dias-festivos/{id}")
    @Operation(summary = "Eliminar día festivo")
    public ResponseEntity<?> eliminarDiaFestivo(@PathVariable Integer id) {
        return asistenciasService.eliminarDiaFestivo(id);
    }

    @PostMapping("/tipo-asistencias")
    @Operation(summary = "Crear tipo de asistencia (JSON)")
    public ResponseEntity<?> crearTipoAsistencia(@Valid @RequestBody TipoAsistenciaRequest body) {
        return asistenciasService.crearTipoAsistencia(body.getNombre());
    }

    @GetMapping("/tipo-asistencias")
    @Operation(summary = "Listar tipos de asistencia")
    public ResponseEntity<?> listarTiposAsistencia() {
        return asistenciasService.listarTiposAsistencia();
    }

    @GetMapping("/tipo-asistencias/{id}")
    @Operation(summary = "Obtener tipo de asistencia por ID")
    public ResponseEntity<?> obtenerTipoAsistenciaPorId(@PathVariable Integer id) {
        return asistenciasService.obtenerTipoAsistenciaPorId(id);
    }

    @PutMapping("/tipo-asistencias/{id}")
    @Operation(summary = "Actualizar tipo de asistencia (JSON)")
    public ResponseEntity<?> actualizarTipoAsistencia(@PathVariable Integer id,
            @Valid @RequestBody TipoAsistenciaRequest body) {
        return asistenciasService.actualizarTipoAsistencia(id, body.getNombre());
    }

    @DeleteMapping("/tipo-asistencias/{id}")
    @Operation(summary = "Eliminar tipo de asistencia")
    public ResponseEntity<?> eliminarTipoAsistencia(@PathVariable Integer id) {
        return asistenciasService.eliminarTipoAsistencia(id);
    }

    @PostMapping("/tipo-registros")
    @Operation(summary = "Crear tipo de registro (JSON)")
    public ResponseEntity<?> crearTipoRegistro(@Valid @RequestBody TipoRegistroRequest body) {
        return asistenciasService.crearTipoRegistro(body.getNombre());
    }

    @GetMapping("/tipo-registros")
    @Operation(summary = "Listar tipos de registro")
    public ResponseEntity<?> listarTiposRegistro() {
        return asistenciasService.listarTiposRegistro();
    }

    @GetMapping("/tipo-registros/{id}")
    @Operation(summary = "Obtener tipo de registro por ID")
    public ResponseEntity<?> obtenerTipoRegistroPorId(@PathVariable Integer id) {
        return asistenciasService.obtenerTipoRegistroPorId(id);
    }

    @PutMapping("/tipo-registros/{id}")
    @Operation(summary = "Actualizar tipo de registro (JSON)")
    public ResponseEntity<?> actualizarTipoRegistro(@PathVariable Integer id,
            @Valid @RequestBody TipoRegistroRequest body) {
        return asistenciasService.actualizarTipoRegistro(id, body.getNombre());
    }

    @DeleteMapping("/tipo-registros/{id}")
    @Operation(summary = "Eliminar tipo de registro")
    public ResponseEntity<?> eliminarTipoRegistro(@PathVariable Integer id) {
        return asistenciasService.eliminarTipoRegistro(id);
    }

    @PostMapping("/registros-asistencia")
    @Operation(summary = "Crear registro de asistencia")
    public ResponseEntity<?> crearRegistroAsistencia(@Valid @RequestBody RegistroAsistenciaRequest body) {
        return asistenciasService.crearRegistroAsistencia(
                body.getIdEmpleado(),
                body.getNumeroEmpleado(),
                body.getFechaInicio(),
                body.getFechaFin(),
                body.getHoraInicio(),
                body.getHoraFin(),
                body.getTipoAsistenciaId(),
                body.getTipoRegistro(),
                body.getMotivo(),
                body.getDescripcion()

        );
    }

    @GetMapping("/registros-asistencia")
    @Operation(summary = "Listar registros de asistencia con paginación y filtros")
    public ResponseEntity<?> listarRegistrosAsistencia(
            Pageable pageable,
            @RequestParam(required = false) String rfc,
            @RequestParam(required = false) Integer tipoAsistenciaId,
            @RequestParam(required = false) String nombreEmpleado,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate desde,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate hasta,
            @RequestParam(required = false) String centroTrabajo,
            @RequestParam(required = false, name = "numeroEmpleado") String numEmpleado,
            @RequestParam(required = false) String tipoRegistro
    ) {
        return asistenciasService.listarRegistrosAsistencia(
                pageable, rfc, tipoAsistenciaId, nombreEmpleado,
                desde, hasta, centroTrabajo, numEmpleado, tipoRegistro
        );
    }



    @GetMapping("/registros-asistencia/{id}")
    @Operation(summary = "Obtener registro de asistencia por ID")
    public ResponseEntity<?> obtenerRegistroAsistenciaPorId(@PathVariable Integer id) {
        return asistenciasService.obtenerRegistroAsistenciaPorId(id);
    }

    @GetMapping("/registros-asistencia/empleado/{id}")
    @Operation(summary = "Obtener registro de asistencia por ID Empleado")
    public ResponseEntity<?> obtenerRegistroAsistenciaPorEmpleadoId(@PathVariable Integer id) {
        return asistenciasService.obtenerRegistroAsistenciaPorEmpleadoId(id);
    }

    @PutMapping("/registros-asistencia/{id}")
    @Operation(summary = "Actualizar registro de asistencia (JSON)")
    public ResponseEntity<?> actualizarRegistroAsistencia(@PathVariable Integer id,
            @Valid @RequestBody RegistroAsistenciaRequest body) {
        return asistenciasService.actualizarRegistroAsistencia(
                id,
                body.getIdEmpleado(),
                body.getNumeroEmpleado(),
                body.getFechaInicio(),
                body.getFechaFin(),
                body.getHoraInicio(),
                body.getHoraFin(),
                body.getTipoAsistenciaId(),
                body.getTipoRegistro(),
                body.getDescripcion(),
                body.getMotivo());
    }

    @DeleteMapping("/registros-asistencia/{id}")
    @Operation(summary = "Eliminar registro de asistencia")
    public ResponseEntity<?> eliminarRegistroAsistencia(@PathVariable Integer id) {
        return asistenciasService.eliminarRegistroAsistencia(id);
    }

     @PostMapping("/registros-asistencia/aplicacion-masiva-inasistencias")
    public ResponseEntity<?> generaMovimientos( @RequestBody List<AltaInansistenciaDTO> lstInasistencias ){

        asistenciasService.generaMovimientosFalta( lstInasistencias  );

        return ResponseEntity.ok().body("{\"msg\": \"Movimientos Generados Satisfactoriamente}");
    }

    @PostMapping(path = "/registros-asistencia/import-async", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Importar registros de asistencia desde Excel (.xlsx) en background (solo archivo + IDs fijos)")
    public ResponseEntity<?> importarAsistenciasAsync(
            @RequestParam("file") MultipartFile file,
            @RequestParam("tipo_asistencia_id") Integer tipoAsistenciaId,
            @RequestParam("tipo_registro") String tipoRegistro) {
        try {
            String procesoId = asistenciasService.iniciarImportAsync(file, tipoAsistenciaId, tipoRegistro);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Archivo recibido; procesamiento en curso",
                    "procesoId", procesoId));
        } catch (IllegalArgumentException iae) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", iae.getMessage()));
        } catch (Exception e) {
            log.error("Error iniciar import-async (asistencias)", e);
            return ResponseEntity.status(500).body(Map.of(
                    "mensaje", "Error al iniciar el proceso",
                    "detalle", e.getMessage()));
        }
    }

    @GetMapping("/registros-asistencia/import-async/{id}/status")
    @Operation(summary = "Consultar estado del proceso de importación")
    public ResponseEntity<?> statusImportAsync(@PathVariable String id) {
        boolean enCurso = asistenciasService.estaEnProceso(id);
        RespuestaCargaAsistencias fin = asistenciasService.obtenerResultado(id);
        if (!enCurso && fin == null)
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(Map.of("enProceso", enCurso));
    }

    @GetMapping("/registros-asistencia/import-async/{id}/resultado")
    @Operation(summary = "Obtener resultado del proceso de importación")
    public ResponseEntity<?> resultadoImportAsync(@PathVariable String id) {
        if (asistenciasService.estaEnProceso(id)) {
            return ResponseEntity.status(202).body(Map.of("mensaje", "Procesando..."));
        }
        RespuestaCargaAsistencias res = asistenciasService.obtenerResultado(id);
        if (res == null)
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(res);
    }

    @PostMapping(path = "/dias-festivos/import-async", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Importar Días Festivos desde Excel (.xlsx) en background (solo archivo)")
    public ResponseEntity<?> iniciarImportDiasFestivosAsync(
            @RequestParam("file") MultipartFile file) {
        try {
            String procesoId = asistenciasService.iniciarImportDiasFestivosAsync(file);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Archivo recibido; procesamiento en curso",
                    "procesoId", procesoId));
        } catch (IllegalArgumentException iae) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", iae.getMessage()));
        } catch (Exception e) {
            log.error("Error iniciar import-async (días festivos)", e);
            return ResponseEntity.status(500).body(Map.of(
                    "mensaje", "Error al iniciar el proceso",
                    "detalle", e.getMessage()));
        }
    }
}
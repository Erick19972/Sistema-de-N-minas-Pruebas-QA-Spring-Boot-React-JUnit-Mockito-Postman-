package rh.api.sistema.configuracion.documentos_adicionales_empleado;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rh.core.persistence.model.DocumentosAdicionalesEmpleadoEntity;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/documentos-adicionales")
@Tag(name = "Documentos Adicionales de Empleado", description = "CRUD de documentos adicionales por empleado")
@Slf4j
public class DocumentosAdicionalesEmpleadoController {

    @Value("${documentos.ruta-base}")
    private String baseStoragePath;

    private final DocumentosAdicionalesEmpleadoService service;

    public DocumentosAdicionalesEmpleadoController(DocumentosAdicionalesEmpleadoService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Crear documento adicional (sube archivo)")
    public ResponseEntity<?> crear(
            @RequestParam Integer idNumeroEmpleado,
            @RequestParam(required = false) String numeroEmpleado,
            @RequestParam(required = false) Integer tipoDocumentoId,
            @RequestParam(required = false) Double monto,
            @RequestParam(required = false) Long usuarioCargaId,
            @RequestParam("archivo") MultipartFile archivo
    ) {
        try {
            DocumentosAdicionalesEmpleadoEntity creado = service.crear(
                    idNumeroEmpleado, numeroEmpleado, tipoDocumentoId, monto, usuarioCargaId, archivo
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (IOException e) {
            log.error("Error creando documento adicional: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "No se pudo guardar el archivo."));
        }
    }

    @GetMapping
    @Operation(summary = "Listar documentos con filtros opcionales")
    public ResponseEntity<List<DocumentosAdicionalesEmpleadoEntity>> listar(
            @RequestParam(required = false) Integer idNumeroEmpleado,
            @RequestParam(required = false) Integer tipoDocumentoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fechaHasta
    ) {
        if (idNumeroEmpleado != null) {
            return ResponseEntity.ok(service.listarPorEmpleado(idNumeroEmpleado));
        }
        if (tipoDocumentoId != null) {
            return ResponseEntity.ok(service.listarPorTipo(tipoDocumentoId));
        }
        if (fechaDesde != null || fechaHasta != null) {
            return ResponseEntity.ok(service.listarPorRangoFecha(fechaDesde, fechaHasta));
        }
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener metadata por ID")
    public ResponseEntity<DocumentosAdicionalesEmpleadoEntity> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @GetMapping("/{id}/archivo")
    @Operation(summary = "Descargar archivo por ID")
    public ResponseEntity<byte[]> descargar(@PathVariable Integer id) {
        String ruta = service.obtenerRutaArchivo(id);
        Path path = Paths.get(ruta);
        try {
            byte[] contenido = Files.readAllBytes(path);
            MediaType mediaType = detectarMediaType(path.getFileName().toString());
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + path.getFileName() + "\"")
                    .body(contenido);
        } catch (IOException e) {
            log.error("Error al leer archivo: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Actualizar metadata y/o reemplazar archivo")
    public ResponseEntity<?> actualizar(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer idNumeroEmpleado,
            @RequestParam(required = false) String numeroEmpleado,
            @RequestParam(required = false) Integer tipoDocumentoId,
            @RequestParam(required = false) Double monto,
            @RequestParam(required = false) Long usuarioCargaId,
            @RequestParam(required = false, name = "archivo") MultipartFile archivo
    ) {
        try {
            var actualizado = service.actualizar(
                    id, idNumeroEmpleado, numeroEmpleado, tipoDocumentoId, monto, usuarioCargaId, archivo
            );
            return ResponseEntity.ok(actualizado);
        } catch (IOException e) {
            log.error("Error actualizando documento adicional: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "No se pudo procesar el archivo."));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar documento (registro y archivo físico)")
    public ResponseEntity<?> eliminar(@PathVariable Integer id) {
        try {
            service.eliminar(id);
            return ResponseEntity.ok(Map.of("mensaje", "Documento eliminado correctamente", "id", id));
        } catch (IOException e) {
            log.error("Error eliminando documento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "No se pudo eliminar el archivo del sistema."));
        }
    }

    @GetMapping("/empleado/{idNumeroEmpleado}")
    @Operation(summary = "Listar documentos por empleado")
    public ResponseEntity<List<DocumentosAdicionalesEmpleadoEntity>> getPorEmpleado(
            @PathVariable Integer idNumeroEmpleado) {
        return ResponseEntity.ok(service.getPorEmpleado(idNumeroEmpleado));
    }

    @GetMapping("/tipo/{tipoDocumentoId}")
    @Operation(summary = "Listar documentos por tipo de documento")
    public ResponseEntity<List<DocumentosAdicionalesEmpleadoEntity>> getPorTipo(
            @PathVariable Integer tipoDocumentoId) {
        return ResponseEntity.ok(service.getPorTipo(tipoDocumentoId));
    }

    @GetMapping("/empleado/{idNumeroEmpleado}/tipo/{tipoDocumentoId}")
    @Operation(summary = "Listar documentos por empleado y tipo")
    public ResponseEntity<List<DocumentosAdicionalesEmpleadoEntity>> getPorEmpleadoYTipo(
            @PathVariable Integer idNumeroEmpleado,
            @PathVariable Integer tipoDocumentoId) {
        return ResponseEntity.ok(service.getPorEmpleadoYTipo(idNumeroEmpleado, tipoDocumentoId));
    }

    @GetMapping("/empleado/{idNumeroEmpleado}/tipo/{tipoDocumentoId}/archivo")
    @Operation(summary = "Descargar el archivo más reciente por empleado y tipo")
    public ResponseEntity<byte[]> descargarPorEmpleadoYTipo(
            @PathVariable Integer idNumeroEmpleado,
            @PathVariable Integer tipoDocumentoId
    ) {
        String ruta = service.obtenerRutaPorEmpleadoYTipo(idNumeroEmpleado, tipoDocumentoId);
        Path path = Paths.get(ruta);
        try {
            byte[] contenido = Files.readAllBytes(path);
            MediaType mediaType = detectarMediaType(path.getFileName().toString());
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + path.getFileName() + "\"")
                    .body(contenido);
        } catch (IOException e) {
            log.error("Error leyendo archivo (empleado={}, tipo={}): {}", idNumeroEmpleado, tipoDocumentoId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // ===== helpers =====
    private MediaType detectarMediaType(String fileName) {
        String n = fileName.toLowerCase();
        if (n.endsWith(".pdf")) return MediaType.APPLICATION_PDF;
        if (n.endsWith(".xml")) return MediaType.APPLICATION_XML;
        if (n.endsWith(".png")) return MediaType.IMAGE_PNG;
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return MediaType.IMAGE_JPEG;
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}

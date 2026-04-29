package rh.api.sistema.configuracion.nomina_recibos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rh.core.persistence.model.RecibosNominaEntity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/recibos-nomina")
@Tag(name = "Recibos Nómina", description = "Endpoints para gestionar recibos de nómina")
@Slf4j
public class NominaRecibosController {

    @Value("${documentos.ruta-base}")
    private String baseStoragePath;

    @Autowired
    private NominaRecibosService service;

    @PostMapping
    @Operation(summary = "Crear recibo de nómina con PDF y XML")
    public ResponseEntity<?> crearRecibo(
            @RequestParam("idRegistroEmpleado") Integer idRegistroEmpleado,
            @RequestParam("idPlazaNomina") Integer idPlazaNomina,
            @RequestParam("numeroCheque") Integer numeroCheque,
            @RequestParam("fechaPago") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fechaPago,
            @RequestParam("periodoInicial") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date periodoInicial,
            @RequestParam("periodoFinal") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date periodoFinal,
            @RequestParam("filePdf") MultipartFile filePdf,
            @RequestParam("fileXml") MultipartFile fileXml
    ) {
        log.info("Controller: crear recibo -> empleado={}, cheque={}", idRegistroEmpleado, numeroCheque);
        try {
            RecibosNominaEntity creado = service.guardarRecibo(
                    idRegistroEmpleado, idPlazaNomina, numeroCheque,
                    fechaPago, periodoInicial, periodoFinal,
                    filePdf, fileXml
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (IOException ex) {
            log.error("Error creando recibo: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al guardar archivos de recibo.");
        }
    }

    @GetMapping
    @Operation(summary = "Listar recibos (opcionalmente por rango de fechaPago)")
    public ResponseEntity<List<RecibosNominaEntity>> listar(
            @RequestParam(value = "fechaDesde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fechaDesde,
            @RequestParam(value = "fechaHasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fechaHasta
    ) {
        log.info("Controller: listar recibos desde={} hasta={}", fechaDesde, fechaHasta);
        List<RecibosNominaEntity> lista = (fechaDesde != null && fechaHasta != null)
                ? service.obtenerPorRangoFechaPago(fechaDesde, fechaHasta)
                : service.obtenerTodos();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener metadata de recibo por ID")
    public ResponseEntity<?> obtenerMeta(@PathVariable Integer id) {
        log.info("Controller: obtener metadata recibo id={}", id);
        RecibosNominaEntity recibo = service.obtenerPorId(id);
        return ResponseEntity.ok(recibo);
    }

    @GetMapping("/{id}/pdf")
    @Operation(summary = "Descargar PDF de recibo por ID")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Integer id) {
        log.info("Controller: descargar PDF recibo id={}", id);
        String ruta = service.obtenerRutaPdf(id);
        Path path = Paths.get(ruta);
        try {
            byte[] contenido = Files.readAllBytes(path);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + path.getFileName() + "\"")
                    .body(contenido);
        } catch (IOException e) {
            log.error("Error al leer PDF: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/{id}/xml")
    @Operation(summary = "Descargar XML de recibo por ID")
    public ResponseEntity<byte[]> descargarXml(@PathVariable Integer id) {
        log.info("Controller: descargar XML recibo id={}", id);
        String ruta = service.obtenerRutaXml(id);
        Path path = Paths.get(ruta);
        try {
            byte[] contenido = Files.readAllBytes(path);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_XML)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + path.getFileName() + "\"")
                    .body(contenido);
        } catch (IOException e) {
            log.error("Error al leer XML: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar recibo de nómina existente")
    public ResponseEntity<?> actualizarRecibo(
            @PathVariable Integer id,
            @RequestParam("idRegistroEmpleado") Integer idRegistroEmpleado,
            @RequestParam("idPlazaNomina")      Integer idPlazaNomina,
            @RequestParam("numeroCheque")       Integer numeroCheque,
            @RequestParam("fechaPago")          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fechaPago,
            @RequestParam("periodoInicial")     @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date periodoInicial,
            @RequestParam("periodoFinal")       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date periodoFinal,
            @RequestParam(value = "filePdf", required = false) MultipartFile filePdf,
            @RequestParam(value = "fileXml", required = false) MultipartFile fileXml
    ) {
        log.info("Controller: actualizar recibo id={} empleado={} cheque={}", id, idRegistroEmpleado, numeroCheque);
        try {
            RecibosNominaEntity actualizado = service.actualizarRecibo(
                    id, idRegistroEmpleado, idPlazaNomina, numeroCheque,
                    fechaPago, periodoInicial, periodoFinal,
                    filePdf, fileXml
            );
            return ResponseEntity.ok(actualizado);
        } catch (IOException ex) {
            log.error("Error actualizando recibo: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar los archivos.");
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar recibo de nómina por ID")
    public ResponseEntity<?> eliminarRecibo(@PathVariable Integer id) {
        log.info("Controller: eliminar recibo id={}", id);
        try {
            service.eliminarRecibo(id);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Recibo eliminado correctamente",
                    "id", id
            ));
        } catch (IOException ex) {
            log.error("Error eliminando recibo: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar los archivos.");
        }
    }
}

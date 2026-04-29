package rh.api.sistema.configuracion.documentos;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import rh.api.sistema.configuracion.documentos.DTOs.AsignarFirmantesRequest;
import rh.api.sistema.configuracion.documentos.DTOs.FirmantesDto;
import rh.api.sistema.configuracion.documentos.DTOs.RegistrarFirmaRequest;
import rh.core.persistence.model.DocumentosEmpleadoEntity;
import rh.core.persistence.repository.DocumentosEmpleadoRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/documentos")
@Tag(name = "Documentos")
@Slf4j
public class DocumentosController {

    @Autowired
    private DocumentosService documentosService;

    @Autowired
    private DocumentosEmpleadoRepository documentosEmpleadoRepository;

    @PostMapping("/updateFiliacionFirmada")
    @Operation(summary = "Actualizar documento firmado de filiación")
    public ResponseEntity<?> updateDocFiliacionByRFC(
            @RequestParam("rfc") String rfc,
            @RequestParam("file") MultipartFile file) {
        return documentosService.updateDocFiliacionByRFC(rfc, file);
    }

    /**
     * Valida un documento, actualizando el usuario que lo validó y la fecha de validación.
     *
     * @param idEmpleado ID del empleado
     * @param tramiteId ID del trámite
     * @param tipoDocumentoId ID del tipo de documento
     * @param usuarioId ID del usuario que valida
     * @return ResponseEntity con el resultado de la validación
     */
    @PutMapping("/empleado/{idEmpleado}/tramite/{tramiteId}/tipo_documento/{tipoDocumentoId}/validar")
    @Operation(summary = "Validar un documento (usuario que valida y fecha de validación)")
    public ResponseEntity<?> validarDocumento(
            @PathVariable Integer idEmpleado,
            @PathVariable Integer tramiteId,
            @PathVariable Integer tipoDocumentoId,
            @RequestParam("usuarioId") Integer usuarioId) {
        return documentosService.validarDocumento(idEmpleado, tramiteId, tipoDocumentoId, usuarioId);
    }

    /**
     * Rechaza un documento, actualizando el usuario que lo rechazó y la fecha de rechazo.
     *
     * @param idEmpleado ID del empleado
     * @param tramiteId ID del trámite
     * @param tipoDocumentoId ID del tipo de documento
     * @param usuarioId ID del usuario que rechaza
     * @return ResponseEntity con el resultado del rechazo
     */
    @PutMapping("/empleado/{idEmpleado}/tramite/{tramiteId}/tipo_documento/{tipoDocumentoId}/rechazar")
    @Operation(summary = "Rechazar un documento (usuario que rechaza y fecha de rechazo)")
    public ResponseEntity<?> rechazarDocumento(
            @PathVariable Integer idEmpleado,
            @PathVariable Integer tramiteId,
            @PathVariable Integer tipoDocumentoId,
            @RequestParam("usuarioId") Integer usuarioId) {
        return documentosService.rechazarDocumento(idEmpleado, tramiteId, tipoDocumentoId, usuarioId);
    }

    /**
     * Elimina un documento, borrándolo tanto de la base de datos como del sistema de archivos.
     *
     * @param idEmpleado ID del empleado
     * @param tramiteId ID del trámite
     * @param tipoDocumentoId ID del tipo de documento
     * @return ResponseEntity con el resultado de la eliminación
     */
    @DeleteMapping("/empleado/{idEmpleado}/tramite/{tramiteId}/tipo_documento/{tipoDocumentoId}")
    @Operation(summary = "Eliminar documento físico y registro de base de datos")
    public ResponseEntity<?> deleteDocumento(
            @PathVariable Integer idEmpleado,
            @PathVariable Integer tramiteId,
            @PathVariable Integer tipoDocumentoId) {
        return documentosService.deleteDocumento(idEmpleado, tramiteId, tipoDocumentoId);
    }

    /**
     * Actualiza el archivo físico de un documento, formateando el nombre con el RFC proporcionado.
     *
     * @param idEmpleado ID del empleado
     * @param tramiteId ID del trámite
     * @param tipoDocumentoId ID del tipo de documento
     * @param rfc RFC para formatear el nombre del archivo
     * @param file Nuevo archivo PDF
     * @return ResponseEntity con el resultado de la actualización
     */
    @PutMapping("/empleado/{idEmpleado}/tramite/{tramiteId}/tipo_documento/{tipoDocumentoId}/file")
    @Operation(summary = "Actualizar archivo y fecha de actualización de un documento, formateando nombre con RFC")
    public ResponseEntity<?> updateFile(
            @PathVariable Integer idEmpleado,
            @PathVariable Integer tramiteId,
            @PathVariable Integer tipoDocumentoId,
            @RequestParam("rfc") String rfc,
            @RequestParam("file") MultipartFile file) {
        return documentosService.updateFile(idEmpleado, tramiteId, tipoDocumentoId, rfc, file);
    }

    /**
     * Obtiene un documento específico de un empleado basado en su trámite y tipo de documento.
     *
     * @param idEmpleado ID del empleado
     * @param tramiteId ID del trámite
     * @param tipoDocumentoId ID del tipo de documento
     * @return Documento encontrado o error si no existe
     */
    @GetMapping("/empleado/{idEmpleado}/tramite/{tramiteId}/tipo_documento/{tipoDocumentoId}")
    @Operation(summary = "Obtener documento de empleado filtrado por trámite y tipo de documento")
    public ResponseEntity<?> getListaDocumentosEmpleado(
            @PathVariable Integer idEmpleado,
            @PathVariable Integer tramiteId,
            @PathVariable Integer tipoDocumentoId) {
        return documentosService.getListaDocumentosEmpleado(idEmpleado, tramiteId, tipoDocumentoId);
    }


    /**
     * Lista todos los documentos de un empleado para un trámite específico.
     *
     * @param idEmpleado ID del empleado
     * @param tramiteId ID del trámite
     * @return Lista de documentos encontrados
     */
    @GetMapping("/empleado/{idEmpleado}/tramite/{tramiteId}")
    @Operation(summary = "Listar documentos de un empleado para un trámite específico")
    public ResponseEntity<?> getListaDocumentosEmpleadoByIdTramite(
            @PathVariable Integer idEmpleado,
            @PathVariable Integer tramiteId) {
        return documentosService.getListaDocumentosEmpleadoByIdTramite(idEmpleado, tramiteId);
    }

    /**
     * Lista todos los documentos de un empleado por su ID.
     *
     * @param idEmpleado ID del empleado
     * @return Lista de documentos encontrados
     */
    @GetMapping("/empleado/{idEmpleado}")
    @Operation(summary = "Listar todos los documentos del empleado por su ID")
    public ResponseEntity<?> listarDocumentosEmpleadoById(@PathVariable Integer idEmpleado) {
        return documentosService.listarDocumentosEmpleadoById(idEmpleado);
    }

    /**
     * Obtiene el archivo PDF de un documento basado en su ID en base de datos.
     *
     * @param idDocumento ID del documento
     * @return Archivo PDF en bytes
     */
    @GetMapping("/{idDocumento}")
    @Operation(summary = "Obtener documento (PDF o XML) por ID de Documento")
    public ResponseEntity<byte[]> getDocumentoById(@PathVariable Integer idDocumento) {
        // 1) Cargar la entidad
        DocumentosEmpleadoEntity documento = documentosEmpleadoRepository.findById(idDocumento)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el documento con ID: " + idDocumento));

        String ruta = documento.getRutaDocumento();
        if (ruta == null || ruta.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "La ruta del documento no está disponible para el ID: " + idDocumento);
        }

        Path path = Paths.get(ruta);
        if (!Files.exists(path)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El archivo no existe en la ruta: " + ruta);
        }

        try {
            byte[] contenido = Files.readAllBytes(path);
            String fileName = path.getFileName().toString().replaceAll("\\s+", "_");

            // 2) Determinar el content-type según la extensión
            String ext = "";
            int idx = fileName.lastIndexOf('.');
            if (idx >= 0) ext = fileName.substring(idx + 1).toLowerCase();

            MediaType mediaType;
            if ("xml".equals(ext)) {
                mediaType = MediaType.APPLICATION_XML;
            } else if ("pdf".equals(ext)) {
                mediaType = MediaType.APPLICATION_PDF;
            } else {
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
            }

            // 3) Devolver como attachment para forzar descarga
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + fileName + "\"")
                    .body(contenido);

        } catch (IOException e) {
            log.error("Error al leer el archivo: {}", e.getMessage(), e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al leer el archivo.");
        }
    }

    /**
     * Guarda un documento único de un empleado, iniciándolo como no validado.
     *
     * @param rfc RFC del empleado
     * @param idRegistroEmpleado ID de registro del empleado
     * @param idTramiteEmpleado ID de trámite del empleado
     * @param tipoDocumentoId Tipo de documento
     * @param file Archivo PDF a guardar
     * @return Resultado de la operación de guardado
     */
    @PostMapping
    @Operation(summary = "Guardar un documento único sin validación inicial")
    public ResponseEntity<?> guardarDocumentoUnico(
            @RequestParam("rfc") String rfc,
            @RequestParam("id_registro_empleado") Integer idRegistroEmpleado,
            @RequestParam("id_tramite_empleado") Integer idTramiteEmpleado,
            @RequestParam("tipo_documento_id") Integer tipoDocumentoId,
            @RequestParam("file") MultipartFile file) {

        return documentosService.guardarDocumentoUnico(
                rfc, idRegistroEmpleado, idTramiteEmpleado,
                tipoDocumentoId, null, null, file);
    }

    /**
     * Obtiene documentos pendientes de firma electronica.
     * Recibe parametros segun la preferencia de lo que se pretende filtrar.
     * @param folio
     * @param tipoTramite
     * @param tipoDocumentoId
     * @param rfc
     * @return
     */
    @GetMapping("/pendientes-firma-electronica")
    @Operation(summary = "Listar documentos no validados que requieren firma electrónica")
    public ResponseEntity<?> getDocumentosPendientesFirmaElectronica(
            @RequestParam(value = "folio",           required = false) String folio,
            @RequestParam(value = "tipo_tramite",    required = false) Integer tipoTramite,
            @RequestParam(value = "tipo_documento",  required = false) Integer tipoDocumentoId,
            @RequestParam(value = "rfc",             required = false) String rfc,
            @RequestParam(value = "estatus",         required = false) String estatusStr,
            @RequestParam(value = "tipo_nota",       required = false, defaultValue = "3") Integer tipoNotaIdNotas
    ) {
        return documentosService.listarDocumentosConFirmaElectronicaPendiente(
                folio, tipoTramite, tipoDocumentoId, rfc, estatusStr, tipoNotaIdNotas
        );
    }

    /**
     * Firmar electrónicamente y guardar documento firmado dentro de documentos_empleado
     *
     * @param usuarioId           ID del usuario que inicia la firma
     * @param idRegistroEmpleado  ID de registro del empleado
     * @param idTramiteEmpleado   ID del trámite del empleado
     * @param tipoDocumentoId     ID del tipo de documento
     * @param documentoId         ID interno del documento en la base de datos
     * @return ResponseEntity con resultado de la operación
     */
    @PostMapping("/firmar")
    @Operation(summary = "Firmar electrónicamente y guardar documento firmado")
    public ResponseEntity<?> firmarElectronico(
            @RequestParam("usuarioId") Integer usuarioId,
            @RequestParam("idRegistroEmpleado") Integer idRegistroEmpleado,
            @RequestParam("idTramiteEmpleado") Integer idTramiteEmpleado,
            @RequestParam("tipoDocumentoId") Integer tipoDocumentoId,
            @RequestParam("documentoId") Integer documentoId    // ← nuevo parámetro
    ) {
        return documentosService.firmarElectronico(
                usuarioId,
                idRegistroEmpleado,
                idTramiteEmpleado,
                tipoDocumentoId,
                documentoId
        );
    }

    /**
     * Funcion para guardar firmantes
     * @param firmantes
     * @return
     */
    @Operation(summary = "Guardar firmantes para firma electrónica")
    @PostMapping("/firma-electronica/firmantes")
    public ResponseEntity<?> guardarFirmantes(@RequestBody List<FirmantesDto> firmantes) {
        return documentosService.guardarFirmantes(firmantes);
    }

    /**
     * Funcion para actualizar firmantes.
     * @param firmante
     * @return
     */
    @Operation(summary = "Actualizar firmante para firma electrónica")
    @PutMapping("/firma-electronica/firmantes")
    public ResponseEntity<?> actualizarFirmante(@RequestBody FirmantesDto firmante) {
        return documentosService.actualizarFirmante(firmante);
    }

    /**
     * Funcion para eliminar firmantes-
     * @param idFirmante
     * @return
     */
    @Operation(summary = "Eliminar firmante por ID")
    @DeleteMapping("/firma-electronica/firmantes/{idFirmante}")
    public ResponseEntity<?> eliminarFirmante(@PathVariable Integer idFirmante) {
        return documentosService.eliminarFirmante(idFirmante);
    }

    /**
     * Funcion para listar firmantes
     * Si se manda parametro de tipo de documento entonces los lista por el tipo
     * de documento id.
     * @param tipoDocumentoId
     * @return
     */
    @Operation(summary = "Listar todos los firmantes con puesto y unidad")
    @GetMapping("/firma-electronica/firmantes")
    public ResponseEntity<?> listarFirmantes(
            @RequestParam(value = "tipo_documento_id", required = false) Integer tipoDocumentoId,
            @RequestParam(value = "habilitado", required = false) Boolean habilitado
            ) {
        return documentosService.listarFirmantes(tipoDocumentoId, habilitado);
    }

    /**
     * Obtener firmante por id firmante.
     * @param idFirmante
     * @return
     */
    @Operation(summary = "Obtener firmante por ID con puesto y unidad")
    @GetMapping("/firma-electronica/firmantes/{idFirmante}")
    public ResponseEntity<?> obtenerFirmante(
            @PathVariable Integer idFirmante) {
        return documentosService.obtenerFirmante(idFirmante);
    }

    /**
     * Asignar usuarios que firmaran a un documento.
     * @param request
     * @return
     */
    @Operation(summary = "Asignar firmantes para firma electrónica a un documento")
    @PostMapping("/firma-electronica/asignar-firmantes")
    public ResponseEntity<?> asignarFirmantes(
            @RequestBody AsignarFirmantesRequest request
    ) {
        documentosService.asignarFirmantes(
                request.getDocumentoId(),
                request.getFirmanteIds()
        );
        return ResponseEntity
                .ok(Map.of("mensaje", "Firmantes asignados correctamente"));
    }

    /**
     * Registra la firma de un firmante, cuandon se completa el numero de firmas
     * requeridas por el documento a firmar se ejecuta la firma definitiva.
     * @param req
     * @return
     */
    @Operation(summary = "Registrar firma individual de un firmante")
    @PostMapping("/firma-electronica")
    public ResponseEntity<?> firmarPorFirmante(
            @RequestBody RegistrarFirmaRequest req
    ) {
        return documentosService.firmarPorFirmante(
                req.getDocumentoId(),
                req.getFirmanteId(),
                req.getUsuarioId()
        );
    }

    /**
     * Lista todos los tipos de acción disponibles para firma electrónica.
     * @return
     */
    @Operation(summary = "Listar tipos de acción de firma electrónica")
    @GetMapping("/firma-electronica/tipo-accion")
    public ResponseEntity<?> getTipoAccionFirmaElectronica() {
        return documentosService.getTipoAccionFirmaElectronica();
    }

    /**
     * Elimina la asignacion de un firmante a un documento al cual ya ha sido asignado.
     * @param documentoId
     * @param firmanteId
     * @return
     */
    @Operation(summary = "Eliminar asignación de firmante a un documento")
    @DeleteMapping("/firma-electronica/asignar-firmantes/{documentoId}/{firmanteId}")
    public ResponseEntity<?> eliminarAsignacionFirmante(
            @PathVariable Integer documentoId,
            @PathVariable Integer firmanteId) {
        documentosService.eliminarAsignacionFirmante(documentoId, firmanteId);
        return ResponseEntity.ok(Map.of("mensaje", "Asignación de firmante eliminada correctamente"));
    }

    @GetMapping("/firma-electronica/{idDocumentoEmpleado}/firmantes")
    @Operation(summary = "Obtener firmantes asignados con filtros opcionales")
    public ResponseEntity<?> obtenerFirmantesAsignados(
            @PathVariable Integer idDocumentoEmpleado,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer tipoAccionId,
            @RequestParam(required = false) Integer usuarioId
    ) {
        return documentosService.obtenerFirmantesAsignados(idDocumentoEmpleado, status, tipoAccionId, usuarioId);
    }

}

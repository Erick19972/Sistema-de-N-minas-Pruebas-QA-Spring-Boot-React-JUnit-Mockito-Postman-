package rh.api.sistema.configuracion.documentos;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import rh.api.sistema.configuracion.constantes.EstatusTramite;
import rh.api.sistema.configuracion.constantes.SignatureStatus;
import rh.api.sistema.configuracion.constantes.TipoDocumento;
import rh.api.sistema.configuracion.documentos.DTOs.DocumentoFirmaElectronicaDTO;
import rh.api.sistema.configuracion.documentos.DTOs.FirmanteInfoDto;
import rh.api.sistema.configuracion.documentos.DTOs.FirmantesDto;
import rh.api.sistema.configuracion.documentos.DTOs.NotaDTO;
import rh.api.sistema.configuracion.notas.NotasService;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.sql.Date;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DocumentosService {

    @Value("${url.servicio-firma}")
    private String externalBaseUrl;

    @Value("${documentos.ruta-base}")
    private String baseStoragePath;

    @Autowired
    private DocsFIliacionRepository docsFiliacionRepository;

    @Autowired
    private TEFiliacionRepository teFiliacionRepository;

    @Autowired
    private DocumentosEmpleadoRepository documentosEmpleadoRepository;

    @Autowired
    private RespuestaFirmaElectronicaRepository respuestaFirmaElectronicaRepository;

    @Autowired
    private FirmantesRepository firmantesRepository;

    @Autowired
    private NotasService notasService;

    @Autowired private DocumentosFirmantesRepository dfRepo;
    @Autowired private DocumentosEmpleadoRepository docRepo;
    @Autowired private TipoDocumentoRepository tipoDocRepo;
    @Autowired private TramiteEmpleadoRepository tramiteEmpleadoRepository;
    @Autowired
    private TipoAccionFirmaElectronicaRepository tipoAccionFirmaElectronicaRepository;
    //@Autowired private FirmanteInfoService firmanteInfoService;
    private final RestTemplate rest;

    @Autowired
    public DocumentosService(RestTemplateBuilder builder) {
        this.rest = builder
                .setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofSeconds(30))
                .build();
    }

    @Transactional
    public ResponseEntity<?> validarDocumento(Integer idEmpleado, Integer tramiteId, Integer tipoDocumentoId, Integer usuarioId) {
        try {
            // Buscar el documento
            List<DocumentosEmpleadoEntity> documentos = documentosEmpleadoRepository
                    .findAllByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoId(idEmpleado, tramiteId, tipoDocumentoId);

            if (documentos.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No se encontró el documento para validar."));
            }

            DocumentosEmpleadoEntity documento = documentos.get(0);

            // Actualizar los campos de validación
            documento.setUsuarioId(usuarioId);
            documento.setFechaValidacion(new Date(System.currentTimeMillis()));
            documento.setValidado(true);

            documentosEmpleadoRepository.save(documento);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Documento validado correctamente.",
                    "id_documento", documento.getId(),
                    "usuario_valido", usuarioId,
                    "fecha_validacion", documento.getFechaValidacion()
            ));
        } catch (Exception e) {
            log.error("Error al validar documento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al validar el documento.");
        }
    }


    @Transactional
    public ResponseEntity<?> rechazarDocumento(Integer idEmpleado, Integer tramiteId, Integer tipoDocumentoId, Integer usuarioId) {
        try {
            // Buscar el documento
            List<DocumentosEmpleadoEntity> documentos = documentosEmpleadoRepository
                    .findAllByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoId(idEmpleado, tramiteId, tipoDocumentoId);

            if (documentos.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No se encontró el documento para validar."));
            }

            DocumentosEmpleadoEntity documento = documentos.get(0);

            // Actualizar los campos de validación
            documento.setUsuarioId(usuarioId);
            documento.setFechaValidacion(new Date(System.currentTimeMillis()));
            documento.setValidado(false);

            documentosEmpleadoRepository.save(documento);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Documento validado correctamente.",
                    "id_documento", documento.getId(),
                    "usuario_valido", usuarioId,
                    "fecha_validacion", documento.getFechaValidacion()
            ));
        } catch (Exception e) {
            log.error("Error al rechazar documento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al rechazar el documento.");
        }
    }

    @Transactional
    public ResponseEntity<?> deleteDocumento(Integer idEmpleado, Integer tramiteId, Integer tipoDocumentoId) {
        try {
            // Buscar el documento
            List<DocumentosEmpleadoEntity> documentos = documentosEmpleadoRepository
                    .findAllByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoId(idEmpleado, tramiteId, tipoDocumentoId);

            if (documentos.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No se encontró el documento para eliminar."));
            }

            DocumentosEmpleadoEntity documento = documentos.get(0);

            // Eliminar archivo físico
            String ruta = documento.getRutaDocumento();
            if (ruta != null && !ruta.isEmpty()) {
                Path path = Paths.get(ruta);
                if (Files.exists(path)) {
                    Files.delete(path);
                } else {
                    log.warn("El archivo físico no existe en la ruta: {}", ruta);
                }
            }

            // Eliminar registro en la base de datos
            documentosEmpleadoRepository.delete(documento);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Documento eliminado correctamente.",
                    "rutaEliminada", ruta
            ));
        } catch (IOException e) {
            log.error("Error al eliminar el archivo físico: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar el archivo físico.");
        } catch (Exception e) {
            log.error("Error general al eliminar documento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar el documento.");
        }
    }

    @Transactional
    public ResponseEntity<?> updateFile(
            Integer idEmpleado,
            Integer tramiteId,
            Integer tipoDocumentoId,
            String rfc,
            MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("El archivo no puede estar vacío.");
            }

            // obtén folio del trámite
            TramiteEmpleadoEntity tramite = tramiteEmpleadoRepository.findById(tramiteId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No se encontró el trámite con ID: " + tramiteId));
            String folio = tramite.getFolio();

            // crea la carpeta por empleado
            File registroDir = new File(baseStoragePath, "registro_empleado_" + idEmpleado);
            if (!registroDir.exists()) {
                registroDir.mkdirs();
            }

            // construye el nombre final del archivo
            String original = file.getOriginalFilename();
            String extension = "";
            if (original != null && original.contains(".")) {
                extension = original.substring(original.lastIndexOf('.'));
            }
            String nombreTipo = TipoDocumento
                    .obtenerNombrePorId(tipoDocumentoId)
                    .toUpperCase()
                    .replaceAll("[^A-Z0-9]", "_");
            String nombreArchivoFinal = String.format(
                    "%s_%s__%s%s",
                    folio,
                    rfc.toUpperCase(),
                    nombreTipo,
                    extension
            );

            // copia al nuevo destino dentro de la carpeta del empleado
            Path destino = Paths.get(registroDir.getAbsolutePath(), nombreArchivoFinal);
            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            List<DocumentosEmpleadoEntity> documentos = documentosEmpleadoRepository
                    .findAllByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoId(
                            idEmpleado, tramiteId, tipoDocumentoId);

            if (documentos.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No se encontró documento para actualizar."));
            }

            DocumentosEmpleadoEntity documento = documentos.get(0);
            documento.setRutaDocumento(destino.toString());
            documento.setFechaActualizacion(new java.sql.Date(System.currentTimeMillis()));
            documentosEmpleadoRepository.save(documento);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Archivo actualizado correctamente.",
                    "ruta", destino.toString()
            ));
        } catch (IOException e) {
            log.error("Error al actualizar archivo: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al guardar el archivo en disco.");
        }
    }


    public ResponseEntity<?> getListaDocumentosEmpleado(Integer idEmpleado, Integer tramiteId, Integer tipoDocumentoId) {
        List<DocumentosEmpleadoEntity> documentos = documentosEmpleadoRepository
                .findAllByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoId(idEmpleado, tramiteId, tipoDocumentoId);

        if (documentos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No se encontraron documentos para el empleado ID " + idEmpleado +
                            ", trámite ID " + tramiteId + ", tipo documento ID " + tipoDocumentoId));
        }

        return ResponseEntity.ok(documentos);
    }


    public ResponseEntity<?> getListaDocumentosEmpleadoByIdTramite(Integer idEmpleado, Integer tramiteId) {
        List<DocumentosEmpleadoEntity> documentos = documentosEmpleadoRepository.findAllByIdRegistroEmpleadoAndIdTramiteEmpleado(idEmpleado, tramiteId);

        if (documentos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No se encontraron documentos para el empleado con ID " + idEmpleado + " y trámite ID " + tramiteId));
        }

        return ResponseEntity.ok(documentos);
    }

    public ResponseEntity<?> listarDocumentosEmpleadoById(Integer idEmpleado) {
        List<DocumentosEmpleadoEntity> documentos = documentosEmpleadoRepository.findAllByIdRegistroEmpleado(idEmpleado);

        if (documentos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No se encontraron documentos para el empleado con ID: " + idEmpleado);
        }

        return ResponseEntity.ok(documentos);
    }


    public ResponseEntity<?> getPdfByIdDocumento(Integer idDocumento) {
        Optional<DocumentosEmpleadoEntity> optionalDoc = documentosEmpleadoRepository.findById(idDocumento);

        if (!optionalDoc.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No se encontró el documento con ID: " + idDocumento);
        }

        DocumentosEmpleadoEntity documento = optionalDoc.get();
        String rutaDocumento = documento.getRutaDocumento();

        if (rutaDocumento == null || rutaDocumento.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("La ruta del documento no está disponible para el ID: " + idDocumento);
        }

        try {
            Path path = Paths.get(rutaDocumento);
            if (!Files.exists(path)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("El archivo no existe en la ruta: " + rutaDocumento);
            }

            byte[] pdfBytes = Files.readAllBytes(path);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + path.getFileName().toString() + "\"")
                    .body(pdfBytes);
        } catch (IOException e) {
            log.error("Error al leer el archivo: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al leer el archivo.");
        }
    }


    @Transactional
    public ResponseEntity<?> updateDocFiliacionByRFC(String rfc, MultipartFile file) {
        try {
            if (file.isEmpty() || !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El archivo debe estar en formato PDF.");
            }

            Optional<DocsFiliacionEntity> optionalDoc = docsFiliacionRepository.findByRfc(rfc);
            if (!optionalDoc.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No hay documentos para el RFC: " + rfc);
            }

            DocsFiliacionEntity doc = optionalDoc.get();

            File directory = new File(baseStoragePath);
            if (!directory.exists()) directory.mkdirs();

            String filename = rfc + "_FILIACION.pdf";
            Path destinationPath = Paths.get(baseStoragePath, filename);
            Files.copy(file.getInputStream(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

            doc.setFiliacion(filename);
            doc.setEstatus("Firmado");
            docsFiliacionRepository.save(doc);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Documento actualizado correctamente.",
                    "path", destinationPath.toString(),
                    "estatus", "Firmado"
            ));
        } catch (IOException e) {
            log.error("Error al guardar documento firmado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al guardar documento.");
        }
    }

    @Transactional
    public ResponseEntity<?> firmarElectronico(
            @RequestParam Integer usuarioId,
            @RequestParam Integer idRegistroEmpleado,
            @RequestParam Integer idTramiteEmpleado,
            @RequestParam Integer tipoDocumentoId,
            @RequestParam Integer documentoId
    ) {
        log.info("--> firmarElectronico usuarioId={}, idRegistroEmpleado={}, idTramiteEmpleado={}, tipoDocumentoId={}, documentoId={}",
                usuarioId, idRegistroEmpleado, idTramiteEmpleado, tipoDocumentoId, documentoId);

        try {
            // 1) Cargar el documento por su ID
            Optional<DocumentosEmpleadoEntity> opt = documentosEmpleadoRepository.findById(documentoId);
            if (opt.isEmpty()) {
                log.warn("Documento no encontrado: documentoId={}", documentoId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No existe el documento con ID: " + documentoId);
            }
            DocumentosEmpleadoEntity original = opt.get();

            // 2) Leer el PDF original desde disco
            String ruta = original.getRutaDocumento();
            if (ruta == null || ruta.isBlank()) {
                log.error("rutaDocumento vacía para documentoId={}", documentoId);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La ruta del documento está vacía; debe existir en disco.");
            }
            Path source = Paths.get(ruta);
            if (!Files.exists(source)) {
                log.error("PDF original no existe en: {}", ruta);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No existe el PDF original en: " + ruta);
            }
            byte[] pdf = Files.readAllBytes(source);

            // 3) Construir payload JSON
            String b64 = Base64.getEncoder().encodeToString(pdf);
            Map<String,Object> payload = new HashMap<>();
            payload.put("folio", "AUTO123");
            payload.put("nombreDocumento", source.getFileName().toString());
            payload.put("fechaHoraDocumento",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            payload.put("archivo", Map.of(
                    "nombre",  source.getFileName().toString(),
                    "contenido", b64
            ));
            payload.put("firmantes", List.of(
                    Map.of(
                            "rfc",        "OISR6702209V1",
                            "nombre",     "OLIVARES SÁNCHEZ RICARDO",
                            "unidad",     "SECRETARÍA DE FINANZAS | SUBSECRETARÍA DE INGRESOS | DIRECCIÓN DE FISCALIZACIÓN",
                            "puesto",     "SECRETARIO",
                            "accion",     "AUTORIZA",
                            "usoFirma",   "CIEGO",
                            "notificar",  true
                    ),
                    Map.of(
                            "rfc",        "ZIME860824F8A",
                            "nombre",     "JUAN PÉREZ PEREZ",
                            "unidad",     "SECRETARÍA DE FINANZAS | SUBSECRETARÍA DE INGRESOS | DIRECCIÓN DE FISCALIZACIÓN",
                            "puesto",     "AUXILIAR ADMINISTRATIVO",
                            "accion",     "ELABORA",
                            "usoFirma",   "CIEGO",
                            "notificar",  true
                    )
            ));

            // 4) Llamada a firmarDocumento
            String urlFirmar = externalBaseUrl + "/documentos/firmarDocumento";
            log.info("POST {}", urlFirmar);
            ResponseEntity<Map> firmaResp = rest.postForEntity(urlFirmar, payload, Map.class);
            Map cuerpo = firmaResp.getBody();

            String idDoc    = Objects.toString(cuerpo.get("idDocumento"), null);
            String idFirmed = Objects.toString(((Map)cuerpo.get("archivoFirmado")).get("idArchivo"), null);
            log.info("Respuesta firma: idDocumento={}, idArchivoFirmado={}", idDoc, idFirmed);

            // 5) Guardar respuesta
            RespuestaFirmaElectronicaEntity respEnt = new RespuestaFirmaElectronicaEntity();
            respEnt.setIdRegistroEmpleado(original.getIdRegistroEmpleado());
            respEnt.setIdTramiteEmpleado(original.getIdTramiteEmpleado());
            respEnt.setTipoDocumentoId(original.getTipoDocumentoId());
            respEnt.setIdDocumento(idDoc);
            respEnt.setNombreDocumento(Objects.toString(cuerpo.get("nombreDocumento"), ""));
            respEnt.setFolio(Objects.toString(cuerpo.get("folio"), ""));
            respEnt.setFechaHoraDocumento(Objects.toString(cuerpo.get("fechaHoraDocumento"), ""));
            respEnt.setCadenaOriginal(Objects.toString(cuerpo.get("cadenaOriginal"), ""));
            respEnt.setArchivoOriginalId(
                    Objects.toString(((Map)cuerpo.get("archivoOriginal")).get("idArchivo"), "")
            );
            respEnt.setArchivoFirmadoId(idFirmed);
            respEnt.setFechaCreacion(new Date(System.currentTimeMillis()));
            respuestaFirmaElectronicaRepository.save(respEnt);

            // 6) Descargar el PDF firmado
            String urlDesc = externalBaseUrl + "/mensajes/obtenerArchivoBinario/" + idFirmed;
            log.info("GET {}", urlDesc);
            ResponseEntity<byte[]> signedResp =
                    rest.exchange(urlDesc, HttpMethod.GET, null, byte[].class);
            byte[] signedPdf = signedResp.getBody();

            // 7) Guardar el firmado en disco y actualizar original
            if (baseStoragePath == null || baseStoragePath.isBlank()) {
                log.error("Propiedad documentos.ruta-base no configurada");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error de configuración interna.");
            }
            Path target = Paths.get(baseStoragePath, "FIRMADO_" + source.getFileName());
            Files.createDirectories(target.getParent());
            Files.write(target, signedPdf,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            original.setRutaDocumento(target.toString());
            original.setValidado(true);
            original.setFechaValidacion(new Date(System.currentTimeMillis()));
            original.setFechaActualizacion(new Date(System.currentTimeMillis()));
            original.setUsuarioId(usuarioId);
            documentosEmpleadoRepository.save(original);

            log.info("PDF firmado guardado en {}", target);
            return ResponseEntity.ok(Map.of(
                    "mensaje",    "Firma completada y documento guardado.",
                    "rutaFirmado", target.toString()
            ));

        } catch (Exception e) {
            log.error("Error en firma electrónica", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar firma electrónica: " + e.getMessage());
        }
    }

    @Transactional
    public ResponseEntity<?> guardarDocumentoUnico(
            String rfc,
            Integer idRegistroEmpleado,
            Integer idTramiteEmpleado,
            Integer tipoDocumentoId,
            Integer usuarioId,
            Date fechaValidacion,
            MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("El archivo no puede estar vacío.");
            }

            // 1) Obtener folio del trámite
            TramiteEmpleadoEntity tramite = tramiteEmpleadoRepository.findById(idTramiteEmpleado)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No se encontró el trámite con ID: " + idTramiteEmpleado));

            String folioTramite = tramite.getFolio();

            // 2) Crear (si no existe) la carpeta de registro para este empleado
            Path registroDir = Paths.get(baseStoragePath,
                    "registro_empleado_" + idRegistroEmpleado);
            Files.createDirectories(registroDir);

            // 3) Determinar el nombre del tipo de documento
            String nombreTipoDocumento = TipoDocumento.obtenerNombrePorId(tipoDocumentoId);
            if (nombreTipoDocumento == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Tipo de documento inválido: " + tipoDocumentoId);
            }

            // 4) Armar nombre final del archivo, conservando su extensión
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = originalFilename.substring(dotIndex);
            }
            String nombreArchivo = String.format(
                    "%s_%s__%s%s",
                    folioTramite,
                    rfc.toUpperCase(),
                    nombreTipoDocumento.toUpperCase().replaceAll("\\s+", "_"),
                    extension
            );

            Path destino = registroDir.resolve(nombreArchivo);
            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            // 5) Persistir en la base de datos
            DocumentosEmpleadoEntity documento = new DocumentosEmpleadoEntity();
            documento.setIdRegistroEmpleado(idRegistroEmpleado);
            documento.setIdTramiteEmpleado(idTramiteEmpleado);
            documento.setTipoDocumentoId(tipoDocumentoId);
            documento.setRutaDocumento(destino.toString());
            documento.setFechaCarga(new Date(System.currentTimeMillis()));
            documento.setUsuarioId(usuarioId);
            documento.setFechaValidacion(fechaValidacion != null
                    ? new Date(fechaValidacion.getTime())
                    : null);
            documento.setValidado(usuarioId != null && fechaValidacion != null ? true : null);

            documentosEmpleadoRepository.save(documento);

            documento = documentosEmpleadoRepository.findById(documento.getId()).orElseThrow(()->new IllegalArgumentException("documentoNoEncontrado"));

            validaFirmantes(documento);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Documento guardado correctamente.",
                    "ruta", destino.toString()
            ));
        } catch (IOException e) {
            log.error("Error al guardar el documento: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al guardar el documento.");
        }
    }


    private void validaFirmantes( DocumentosEmpleadoEntity documento ){

        ResponseEntity<?> firmRes = listarFirmantes(documento.getTipoDocumentoId(), true);
        if (firmRes.getStatusCode() == HttpStatus.OK) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> lista = (List<Map<String, Object>>) ((Map<?, ?>) firmRes.getBody())
                    .get("firmantes");

            if(lista != null && !lista.isEmpty()){

                List<Integer> firmantes = new ArrayList<>();
                for (Map<String, Object> m : lista) {
                    firmantes.add((Integer) m.get("id"));
                }
                asignarFirmantes(documento.getId(), firmantes);

            }
        }

    }


    private void validarPDF(MultipartFile... files) throws IOException {
        for (MultipartFile file : files) {
            if (!file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                throw new IOException("Todos los archivos deben estar en formato PDF.");
            }
        }
    }

    @Transactional(readOnly = true, propagation = Propagation.SUPPORTS)
    public ResponseEntity<?> listarDocumentosConFirmaElectronicaPendiente(
            String folio,
            Integer tipoTramite,
            Integer tipoDocumentoId,
            String rfc,
            String estatusStr,
            Integer tipoNotaIdNotas
    ) {
        try {
            // 1) parseo de 'estatus'
            Boolean estatus = null;
            boolean estatusNull = false;
            boolean filtrarEstatus = true;

            if (estatusStr == null) {
                filtrarEstatus = false;
            } else if ("true".equalsIgnoreCase(estatusStr)) {
                estatus = Boolean.TRUE;
            } else if ("false".equalsIgnoreCase(estatusStr)) {
                estatus = Boolean.FALSE;
            } else if ("null".equalsIgnoreCase(estatusStr)) {
                estatusNull = true;
            } else {
                return ResponseEntity.badRequest().body("El valor de 'estatus' debe ser true, false o null.");
            }

            // 2) documentos base
            List<DocumentoFirmaElectronicaDTO> docs = !filtrarEstatus
                    ? documentosEmpleadoRepository.findDetalleDocumentosFirmaElectronicaPendienteSinEstatus(
                    folio, tipoTramite, tipoDocumentoId, rfc)
                    : documentosEmpleadoRepository.findDetalleDocumentosFirmaElectronicaPendiente(
                    folio, tipoTramite, tipoDocumentoId, rfc, estatus, estatusNull);

            if (docs.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No se encontraron documentos.");
            }

            // 3) firmantes
            List<Integer> docIds = docs.stream().map(DocumentoFirmaElectronicaDTO::getId).toList();
            List<FirmanteAsignadoRow> rows = dfRepo.findFirmantesInfoByDocumentoIds(docIds);

            Map<Integer, List<FirmanteInfoDto>> porDocumento = new HashMap<>();
            for (FirmanteAsignadoRow r : rows) {
                FirmanteInfoDto info = new FirmanteInfoDto();
                info.setId(r.getFirmanteId());
                info.setUsuarioId(r.getUsuarioId());
                info.setTipoDocumentoId(r.getTipoDocumentoId());
                info.setTipoAccionId(r.getTipoAccionId());
                info.setAccionNombre(r.getAccionNombre());
                info.setUsoFirma(r.getUsoFirma());
                info.setNotificar(r.getNotificar());
                info.setUsuarioRfc(r.getUsuarioRfc());
                info.setUsuarioNombre(r.getUsuarioNombre());
                info.setPuestoName(r.getPuestoName());
                info.setUnidad(r.getUnidad());
                info.setStatus(r.getStatus());
                info.setFechaFirma(r.getFechaFirma());
                info.setOrdenFirma(r.getOrdenFirma());
                porDocumento.computeIfAbsent(r.getDocumentoId(), k -> new ArrayList<>()).add(info);
            }
            for (var d : docs) {
                d.setFirmantes(porDocumento.getOrDefault(d.getId(), Collections.emptyList()));
            }

            // 4) NOTAS por TRÁMITE
            if (tipoNotaIdNotas != null) {
                long conNotas = 0;
                for (var d : docs) {
                    Integer tramiteId = d.getIdTramiteEmpleado();
                    List<rh.core.persistence.model.NotaEntity> notas =
                            (tramiteId == null)
                                    ? Collections.emptyList()
                                    : notasService.obtenerNotasPorTramiteYTipo(tramiteId, tipoNotaIdNotas); // <-- AQUÍ

                    List<NotaDTO> listaDto = (notas == null ? Collections.<rh.core.persistence.model.NotaEntity>emptyList() : notas)
                            .stream()
                            .map(this::toNotaDTO)
                            .collect(Collectors.toList());

                    if (!listaDto.isEmpty()) conNotas++;
                    d.setNotas(listaDto);
                }
                log.info("[NOTAS] documentos con notas (por trámite): {} de {}", conNotas, docs.size());
            } else {
                for (var d : docs) d.setNotas(Collections.emptyList());
                log.info("[NOTAS] tipoNotaIdNotas == null; 'notas' queda vacío.");
            }

            // 5) Ordenar: con notas primero
            /*docs.sort(
                    Comparator
                            .comparing((DocumentoFirmaElectronicaDTO d) -> d.getNotas() == null || d.getNotas().isEmpty())
                            .thenComparing(DocumentoFirmaElectronicaDTO::getId,
                                    Comparator.nullsLast(Comparator.naturalOrder()))
            );*/

            docs.sort(
                    Comparator.comparing(DocumentoFirmaElectronicaDTO::getId).reversed()
            );


            return ResponseEntity.ok(docs);

        } catch (Exception e) {
            log.error("Error al consultar documentos de firma electrónica:", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al consultar los documentos.");
        }
    }

    // Helper para mapear NotaEntity -> NotaDTO
    private NotaDTO toNotaDTO(rh.core.persistence.model.NotaEntity n) {
        NotaDTO dto = new NotaDTO();
        dto.setId(n.getId());
        dto.setTramiteEmpleadoId(n.getTramiteEmpleadoId());
        dto.setTipoNotaId(n.getTipoNotaId());
        dto.setDescripcion(n.getDescripcion());
        dto.setRevisada(n.getRevisada());
        dto.setFechaCreacion(n.getFechaCreacion());
        dto.setFechaRevision(n.getFechaRevision());
        dto.setUsuarioRevisionId(n.getUsuarioRevisionId());
        return dto;
    }

    @Transactional
    public ResponseEntity<?> guardarFirmantes(List<FirmantesDto> firmantes) {
        try {
            List<FirmantesEntity> entities = new ArrayList<>();

            for (FirmantesDto req : firmantes) {
                // Validar que usoFirma sea exactamente "CIEGO"
                String usoFirma = req.getUsoFirma();
                if (usoFirma == null || !usoFirma.equalsIgnoreCase("CIEGO")) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of(
                                    "mensaje", "Valor inválido para 'usoFirma': " + usoFirma,
                                    "detalle", "Solo se permite el valor 'CIEGO'"
                            ));
                }

                // Crear firmante con habilitado=true
                FirmantesEntity e = new FirmantesEntity();
                e.setUsuarioId(req.getUsuarioId());
                e.setTipoDocumentoId(req.getTipoDocumentoId());
                e.setTipoAccionId(req.getTipoAccionId());
                e.setUsoFirma(usoFirma.toUpperCase());
                e.setNotificar(req.getNotificar());
                e.setOrden(req.getOrden());
                e.setPuesto(req.getPuesto());
                e.setUnidad(req.getUnidad());          
                e.setHabilitado(true); // se guarda habilitado por defecto

                entities.add(e);
            }

            List<FirmantesEntity> saved = firmantesRepository.saveAll(entities);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "mensaje", "Firmantes guardados correctamente.",
                            "firmantes", saved
                    ));

        } catch (Exception e) {
            log.error("Error al guardar firmantes: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al guardar firmantes."));
        }
    }

    @Transactional
    public ResponseEntity<?> actualizarFirmante(FirmantesDto req) {
        try {
            if (req.getId() == null) {
                return ResponseEntity
                        .badRequest()
                        .body(Map.of("mensaje", "El id del firmante es obligatorio."));
            }
            Optional<FirmantesEntity> opt = firmantesRepository.findById(req.getId());
            if (opt.isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of("mensaje", "Firmante no encontrado con id " + req.getId()));
            }
            FirmantesEntity e = opt.get();
            e.setUsuarioId(req.getUsuarioId());
            e.setTipoDocumentoId(req.getTipoDocumentoId());
            e.setTipoAccionId(req.getTipoAccionId());
            e.setUsoFirma(req.getUsoFirma());
            e.setNotificar(req.getNotificar());
            e.setOrden(req.getOrden());
            e.setPuesto(req.getPuesto());
            e.setUnidad(req.getUnidad());
            firmantesRepository.save(e);

            return ResponseEntity.ok(Map.of(
                    "mensaje",   "Firmante actualizado correctamente.",
                    "firmante",  e
            ));
        } catch (Exception ex) {
            log.error("Error al actualizar firmante: {}", ex.getMessage(), ex);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al actualizar firmante."));
        }
    }

    @Transactional
    public ResponseEntity<?> eliminarFirmante(Integer idFirmante) {
        try {
            Optional<FirmantesEntity> opt = firmantesRepository.findById(idFirmante);
            if (opt.isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of("mensaje", "Firmante no encontrado con id " + idFirmante));
            }

            FirmantesEntity firmante = opt.get();

            // En lugar de eliminar, deshabilitamos
            firmante.setHabilitado(false);
            firmantesRepository.save(firmante);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Firmante deshabilitado correctamente.",
                    "idFirmante", idFirmante
            ));
        } catch (Exception ex) {
            log.error("Error al deshabilitar firmante: {}", ex.getMessage(), ex);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al deshabilitar firmante."));
        }
    }

    public ResponseEntity<?> listarFirmantes(Integer tipoDocumentoId, Boolean habilitado) {
        try {
            
            /*List<FirmantesEntity> lista = tipoDocumentoId != null
                    ? firmantesRepository.findAllByTipoDocumentoId(tipoDocumentoId)
                    : firmantesRepository.findAll();

            List<Map<String, Object>> resultado = lista.stream().map(f -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id",               f.getId());
                m.put("usuarioId",        f.getUsuarioId());
                m.put("tipoDocumentoId",  f.getTipoDocumentoId());
                m.put("tipoAccionId",     f.getTipoAccionId());
                m.put("usoFirma",         f.getUsoFirma());
                m.put("notificar",        f.getNotificar());
                m.put("orden",            f.getOrden());
                m.put("puesto",           f.getPuesto());
                m.put("unidad",           f.getUnidad());
                return m;
            }).toList();*/
            
            List<Object[]> raws = firmantesRepository.findAllWithPuestoUnidadAndUser(tipoDocumentoId, habilitado);
            if (raws.isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.NO_CONTENT)
                        .body(Collections.singletonMap("mensaje", "No se encontraron firmantes."));
            }

            List<Map<String,Object>> lista = new ArrayList<>();
            for (Object[] r : raws) {
                Map<String,Object> m = new HashMap<>();
                m.put("id",               ((Number) r[0]).intValue());
                m.put("usuarioId",        ((Number) r[1]).intValue());
                m.put("tipoDocumentoId",  ((Number) r[2]).intValue());
                m.put("tipoAccionId",     ((Number) r[3]).intValue());
                m.put("accionNombre",     r[4]);
                m.put("usoFirma",         r[5]);
                m.put("notificar",        r[6]);
                m.put("usuarioRfc",       r[7]);
                m.put("usuarioNombre",    r[8]);
                m.put("puesto",           r[9]);
                m.put("unidad",           r[10]);
                m.put("ordenFirma",       r[11]);
                lista.add(m);
            }

            Map<String,Object> body = new HashMap<>();
            body.put("mensaje",   "Firmantes encontrados.");
            body.put("firmantes", lista);
            return ResponseEntity.ok(body);

            /*return ResponseEntity.ok(Map.of(
                    "mensaje", "Firmantes encontrados.",
                    "firmantes", raws
            ));*/

        } catch (Exception e) {
            log.error("Error al listar firmantes: {}", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al listar firmantes."));
        }
    }


    public ResponseEntity<?> obtenerFirmante(Integer idFirmante) {
        try {
            List<Object[]> rows = firmantesRepository.findOneWithPuestoUnidadAndUser(idFirmante);
            if (rows.isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of("mensaje", "Firmante no encontrado con id " + idFirmante));
            }
            Object[] r = rows.get(0);
            Map<String,Object> dto = new HashMap<>();
            dto.put("id",               ((Number) r[0]).intValue());
            dto.put("usuarioId",        ((Number) r[1]).intValue());
            dto.put("tipoDocumentoId",  ((Number) r[2]).intValue());
            dto.put("tipoAccionId",     ((Number) r[3]).intValue());
            dto.put("accionNombre",     r[4]);
            dto.put("usoFirma",         r[5]);
            dto.put("notificar",        r[6]);
            dto.put("usuarioRfc",       r[7]);
            dto.put("usuarioNombre",    r[8]);
            dto.put("puestoName",       r[9]);
            dto.put("unidad",           r[10]);

            return ResponseEntity.ok(Map.of(
                    "mensaje",  "Firmante encontrado.",
                    "firmante", dto
            ));
        } catch (Exception e) {
            log.error("Error al obtener firmante: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al obtener firmante."));
        }
    }

    /**
     * Asigna o reasigna los firmantes para un documento.
     */
    @Transactional
    public void asignarFirmantes(int documentoId, List<Integer> firmanteIds) {
        dfRepo.deleteAll(dfRepo.findAllByDocumentoEmpleadoId(documentoId));
        for (Integer fid : firmanteIds) {
            FirmantesEntity firmante = firmantesRepository.findById(fid)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Firmante no encontrado con id " + fid));
            DocumentosFirmantesEntity df = new DocumentosFirmantesEntity();
            df.setDocumentoEmpleadoId(documentoId);
            df.setFirmanteId(fid);
            df.setOrden(firmante.getOrden());
            dfRepo.save(df);
        }
    }

    /**
     * Mapea el resultado de la consulta nativa a un DTO con todos los datos del firmante.
     */
    public FirmanteInfoDto obtenerPorFirmanteId(Integer idFirmante) {
        var rows = firmantesRepository.findOneWithPuestoUnidadAndUser(idFirmante);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Firmante no encontrado: " + idFirmante);
        }
        Object[] r = rows.get(0);
        FirmanteInfoDto info = new FirmanteInfoDto();
        info.setId(((Number) r[0]).intValue());
        info.setUsuarioId(((Number) r[1]).intValue());
        info.setTipoDocumentoId(((Number) r[2]).intValue());
        info.setTipoAccionId(((Number) r[3]).intValue());
        info.setAccionNombre((String) r[4]);
        info.setUsoFirma((String) r[5]);
        info.setNotificar((Boolean) r[6]);
        info.setUsuarioRfc((String) r[7]);
        info.setUsuarioNombre((String) r[8]);
        info.setPuestoName((String) r[9]);
        info.setUnidad((String) r[10]);
        return info;
    }

    @Transactional
    public ResponseEntity<?> firmarPorFirmante(int documentoId, int firmanteId, int usuarioId) {
        log.info("--> firmarPorFirmante documentoId={}, firmanteId={}, usuarioId={}", documentoId, firmanteId, usuarioId);

        try {
            // 1. Obtener asignación del firmante actual para el documento
            DocumentosFirmantesEntity dfActual = dfRepo
                    .findByDocumentoEmpleadoIdAndFirmanteId(documentoId, firmanteId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Firmante no asignado a este documento"));

            // 2. Validar que el firmante esté habilitado
            FirmantesEntity firmante = firmantesRepository.findById(firmanteId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Firmante no encontrado"));

            if (Boolean.FALSE.equals(firmante.getHabilitado())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("mensaje", "Este firmante no está habilitado para firmar el documento."));
            }

            Integer ordenActual = dfActual.getOrden();
            if (ordenActual == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("mensaje", "No se ha configurado el campo 'orden' para este firmante."));
            }

            // 3. Obtener todas las asignaciones activas (firmantes habilitados)
            List<DocumentosFirmantesEntity> todasAsignaciones = dfRepo.findAllByDocumentoEmpleadoId(documentoId);

            // 4. Validar orden: solo se deben considerar firmantes habilitados
            for (DocumentosFirmantesEntity asignacion : todasAsignaciones) {
                if (asignacion.getFirmanteId().equals(firmanteId)) continue;

                Optional<FirmantesEntity> f = firmantesRepository.findById(asignacion.getFirmanteId());
                if (f.isEmpty() || Boolean.FALSE.equals(f.get().getHabilitado())) continue;

                if (asignacion.getStatus() != SignatureStatus.SIGNED && asignacion.getOrden() < ordenActual) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("mensaje", "Falta autorización de firmante(s) con orden " + asignacion.getOrden()));
                }
            }

            // 5. Registrar la firma
            dfActual.setStatus(SignatureStatus.SIGNED);
            dfActual.setFechaFirma(java.sql.Timestamp.valueOf(LocalDateTime.now()));
            dfRepo.save(dfActual);

            // 6. Verificar si ya se firmaron todos los firmantes habilitados
            long firmantesHabilitados = todasAsignaciones.stream()
                    .filter(df -> {
                        Optional<FirmantesEntity> f = firmantesRepository.findById(df.getFirmanteId());
                        return f.isPresent() && Boolean.TRUE.equals(f.get().getHabilitado());
                    }).count();

            long firmantesFirmados = todasAsignaciones.stream()
                    .filter(df -> {
                        Optional<FirmantesEntity> f = firmantesRepository.findById(df.getFirmanteId());
                        return f.isPresent() &&
                                Boolean.TRUE.equals(f.get().getHabilitado()) &&
                                df.getStatus() == SignatureStatus.SIGNED;
                    }).count();

            // 7. Si todos los firmantes habilitados ya firmaron → Finalizar documento
            if (firmantesFirmados >= firmantesHabilitados) {
                return finalizarFirmaElectronica(documentoId, usuarioId);
            }

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Firma registrada correctamente.",
                    "faltanFirmas", firmantesHabilitados - firmantesFirmados
            ));

        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception e) {
            log.error("Error en firmarPorFirmante:", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al procesar la firma", "detalle", e.getMessage()));
        }
    }

    @Transactional
    protected ResponseEntity<?> finalizarFirmaElectronica(int documentoId, int usuarioId) {
        try {
            // 1. Cargar documento
            DocumentosEmpleadoEntity doc = documentosEmpleadoRepository
                    .findById(documentoId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            Path source = Paths.get(doc.getRutaDocumento());
            byte[] pdf = Files.readAllBytes(source);

            // 2. Construir lista de firmantes
            List<Map<String, Object>> firmantesPayload = dfRepo
                    .findAllByDocumentoEmpleadoId(documentoId)
                    .stream()
                    .map(df -> {
                        FirmanteInfoDto info = obtenerPorFirmanteId(df.getFirmanteId());
                        Map<String, Object> entry = new HashMap<>();
                        entry.put("rfc",       info.getUsuarioRfc());
                        entry.put("nombre",    info.getUsuarioNombre());
                        entry.put("unidad",    info.getUnidad());
                        entry.put("puesto",    info.getPuestoName());
                        entry.put("accion",    info.getAccionNombre());
                        entry.put("usoFirma",  info.getUsoFirma());
                        entry.put("notificar", info.getNotificar());
                        return entry;
                    })
                    .collect(Collectors.toList());

            // 3. Preparar payload para firma
            Map<String, Object> payload = new HashMap<>();
            payload.put("folio",           String.valueOf(doc.getId()));
            payload.put("nombreDocumento", source.getFileName().toString());
            payload.put("fechaHoraDocumento",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            payload.put("archivo", Map.of(
                    "nombre",    source.getFileName().toString(),
                    "contenido", Base64.getEncoder().encodeToString(pdf)
            ));
            payload.put("firmantes", firmantesPayload);

            // 4. Llamada al servicio externo
            ResponseEntity<Map> resp = rest.postForEntity(
                    externalBaseUrl + "/documentos/firmarDocumento",
                    payload, Map.class
            );
            String firmadoId = ((Map) resp.getBody().get("archivoFirmado")).get("idArchivo").toString();

            // 5. Descargar PDF firmado
            byte[] signedPdf = rest.exchange(
                    externalBaseUrl + "/mensajes/obtenerArchivoBinario/" + firmadoId,
                    HttpMethod.GET, null, byte[].class
            ).getBody();
            Path target = Paths.get(baseStoragePath, "FIRMADO_" + source.getFileName());
            Files.createDirectories(target.getParent());
            Files.write(target, signedPdf, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // Actualizar entidad y devolver OK
            doc.setRutaDocumento(target.toString());
            doc.setValidado(true);
            doc.setFechaValidacion(new Date(System.currentTimeMillis()));
            doc.setUsuarioId(usuarioId);
            doc.setFechaActualizacion(new Date(System.currentTimeMillis()));
            documentosEmpleadoRepository.save(doc);

            // 7. Buscar y actualizar trámite a "FINALIZADO"
            TramiteEmpleadoEntity tramite = tramiteEmpleadoRepository.findById(doc.getIdTramiteEmpleado())
                    .orElse(null);
            if (tramite != null) {
                tramite.setEstatus(EstatusTramite.APLICAR_MOVIMIENTOS.getStr());
                tramiteEmpleadoRepository.save(tramite);
            }

            // 8. Respuesta exitosa
            return ResponseEntity.ok(Map.of(
                    "mensaje",     "Firma definitiva completada",
                    "rutaFirmado", target.toString()
            ));

        } catch (IOException e) {
            log.error("Error en firma final", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar firma definitiva: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> getTipoAccionFirmaElectronica() {
        List<TipoAccionFirmaElectronicaEntity> acciones = tipoAccionFirmaElectronicaRepository.findAll();
        if (acciones.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", "No se encontraron tipos de acción de firma electrónica."));
        }
        return ResponseEntity.ok(acciones);
    }

    @Transactional
    public void eliminarAsignacionFirmante(int documentoId, int firmanteId) {
        dfRepo.findByDocumentoEmpleadoIdAndFirmanteId(documentoId, firmanteId)
                .ifPresent(dfRepo::delete);
    }

    public ResponseEntity<?> obtenerFirmantesAsignados(Integer idDocumentoEmpleado, String status, Integer tipoAccionId, Integer usuarioId) {
        try {
            List<DocumentosFirmantesEntity> asignaciones = dfRepo.findAllByDocumentoEmpleadoId(idDocumentoEmpleado);

            if (asignaciones.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("mensaje", "No hay firmantes asignados a este documento."));
            }

            List<FirmanteInfoDto> firmantes = asignaciones.stream()
                    .map(df -> {
                        FirmanteInfoDto info = obtenerPorFirmanteId(df.getFirmanteId());
                        info.setStatus(df.getStatus().name());
                        info.setFechaFirma(df.getFechaFirma());
                        return info;
                    })
                    .filter(dto -> (status == null || dto.getStatus().equalsIgnoreCase(status)))
                    .filter(dto -> (tipoAccionId == null || dto.getTipoAccionId().equals(tipoAccionId)))
                    .filter(dto -> (usuarioId == null || dto.getUsuarioId().equals(usuarioId)))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Firmantes asignados encontrados.",
                    "firmantes", firmantes
            ));

        } catch (Exception e) {
            log.error("Error al obtener firmantes asignados: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al obtener firmantes asignados."));
        }
    }

}

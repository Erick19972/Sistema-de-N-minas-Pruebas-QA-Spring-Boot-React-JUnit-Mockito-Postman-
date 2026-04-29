package rh.api.sistema.configuracion.fup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;

import rh.api.sistema.configuracion.catalogos.tipo_documentos.TipoDocumentosService;
import rh.api.sistema.configuracion.constantes.TipoDocumento;
import rh.api.sistema.configuracion.constantes.TipoFolio;
import rh.api.sistema.configuracion.documentos.DocumentosService;
import rh.api.sistema.configuracion.empleado.EmpleadoService;
import rh.api.sistema.configuracion.fup.interfaces.*;
import rh.api.sistema.configuracion.nivel_maximo_estudios.NivelMaximoEstudiosService;
import rh.api.sistema.folios.FolioService;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.*;

import org.springframework.core.io.ResourceLoader;
import rh.core.utils.HtmlToPdfConverter;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import java.sql.Date;
import java.util.Optional;


@Slf4j
@Service
public class FupService {

    private final Integer MOVIMIENTOS = 1;
    private final Integer TIPO_MOVIMIENTO = 2;
    private final Integer SUSTITUIDOS = 3;
    private final Integer RECURSOS = 4;

    private final HtmlToPdfConverter htmlToPdfConverter = new HtmlToPdfConverter();

    @Autowired
    private FupRepository fupRepository;

    @Autowired
    private TabeSpRepository tabeSpRepository;

    @Autowired
    private FiliacionRepository filiacionRepository;

    @Autowired
    private EmpleadoFupService empleadoFupService;

    @Autowired
    private FolioService folioService;

    @Autowired
    private EmpleadoService empleadoService;

    @Autowired
    private TipoDocumentosService tipoDocumentosService;

    @Autowired
    private DocumentosService documentosService;

    @Autowired
    private TipoMovimientoRepository tipoMovimientoRepository;

    @Autowired
    private MovimientosFupRepository movimientosFupRepository;

    @Autowired
    private TipoMovimientoFupRepository tipoMovimientoFupRepository;

    @Autowired
    private SustituidoFupRepository sustituidoFupRepository;

    @Autowired
    private FupPlazasNominaRepository fupPlazasNominaRepository;

    @Autowired
    private NivelMaximoEstudiosService nivelMaximoEstudiosService;

    @Autowired
    private GeneroRepository generoRepository;

    @Autowired
    private RecursoFupRepository recursoFupRepository;

    @Autowired
    private ResourceLoader resourceLoader; // Inyección de ResourceLoader

    @Autowired
    private DocsFIliacionRepository docsFiliacionRepository;

    @Autowired
    private TramiteEmpleadoRepository tramiteEmpleadoRepository;

    private static final String JASPER_TEMPLATE_PATH = "classpath:reportes/ReporteFup.jrxml"; // Ruta de la plantilla

    @Autowired
    private DocumentosEmpleadoRepository documentosEmpleadoRepository;

    @Value("${documentos.ruta-base}")
    private String BASE_STORAGE_PATH;

    @Transactional
    public ResponseEntity<Map<String, String>> guardarFup(FupData request) {
        Map<String, String> response = new HashMap<>();
        try {
            // Validaciones y guardado de entidades FUP
            validarEstructuraFup(request);
            if (request.getFup() == null) {
                throw new IllegalArgumentException("El FUP no puede ser null");
            }
            FupEntity fupEntity = fupRepository.saveAndFlush(request.getFup());
            for (MovimientosFupEntity mov : request.getMovimientosFupEntities()) {
                mov.setFupId(fupEntity.getId());
                movimientosFupRepository.save(mov);
            }
            for (TipoMovimientoFupEntity tm : request.getTipoMovimientoFupEntities()) {
                tm.setFupId(fupEntity.getId());
                tipoMovimientoFupRepository.save(tm);
            }
            for (SustituidoFupEntity sf : request.getSustituidoFupEntities()) {
                sf.setFupId(fupEntity.getId());
                sustituidoFupRepository.save(sf);
            }
            for (FupPlazasNomina fp : request.getPlazasNominasFupEntities()) {
                fp.setFupId(fupEntity.getId());
                fupPlazasNominaRepository.save(fp);
            }
            for (RecursoFupEntity rf : request.getRecursoFupEntities()) {
                rf.setFupId(fupEntity.getId());
                recursoFupRepository.save(rf);
            }

            // Obtener folio del trámite
            TramiteEmpleadoEntity tramite = tramiteEmpleadoRepository
                    .findById(request.getIdTramiteEmpleado())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No se encontró el trámite con ID: " + request.getIdTramiteEmpleado()));
            String folio = tramite.getFolio();

            // Crear carpeta para el empleado
            Integer empId = request.getFup().getEmpleadoId();
            // Path carpeta = Paths.get(BASE_STORAGE_PATH, "registro_empleado_" + empId);
            Path carpeta = Paths.get(BASE_STORAGE_PATH);
            Files.createDirectories(carpeta);

            // Generar PDF en esa carpeta
            generaFupPDFEnRuta(request, carpeta.toString());

            // Renombrar el PDF a "{folio}_{RFC}__FUP.pdf"
            String rfc = request.getFup().getRfc().toUpperCase().replaceAll("[^A-Z0-9]", "");
            String antiguo = rfc + "_FUP.pdf";
            String nuevo = String.format("%s_%s__FUP.pdf", folio, rfc);
            Path antiguoPath = carpeta.resolve(antiguo);
            Path nuevoPath = carpeta.resolve(nuevo);
            Files.move(antiguoPath, nuevoPath, StandardCopyOption.REPLACE_EXISTING);

            // Registrar en documentos_empleado
            DocumentosEmpleadoEntity doc = new DocumentosEmpleadoEntity();
            doc.setIdRegistroEmpleado(empId);
            doc.setIdTramiteEmpleado(request.getIdTramiteEmpleado());
            doc.setTipoDocumentoId(TipoDocumento.FUP.getId());
            doc.setRutaDocumento(nuevoPath.toString());
            doc.setFechaCarga(new java.sql.Date(System.currentTimeMillis()));
            documentosEmpleadoRepository.save(doc);

            // Asignar firmantes
            ResponseEntity<?> firmRes = documentosService.listarFirmantes(TipoDocumento.FUP.getId(), true);
            if (firmRes.getStatusCode() == HttpStatus.OK) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> lista = (List<Map<String, Object>>) ((Map<?, ?>) firmRes.getBody())
                        .get("firmantes");
                List<Integer> ids = lista.stream()
                        .map(m -> (Integer) m.get("id"))
                        .toList();
                documentosService.asignarFirmantes(doc.getId(), ids);
            }

            response.put("mensaje", "FUP guardado y documento generado con éxito.");
            response.put("path", nuevoPath.toString());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("Error al guardar FUP: {}", e.getMessage(), e);
            response.put("mensaje", "Error al guardar FUP: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private void validarEstructuraFup(FupData request) {
        FupEntity fup = request.getFup();

        if (fup == null) {
            throw new IllegalArgumentException("El objeto FUP no puede ser nulo.");
        }

        // Validar longitudes si aplica
        if (fup.getTipoNomina() != null && fup.getTipoNomina().length() > 30) {
            throw new IllegalArgumentException("El campo tipo nomina excede los 30 caracteres.");
        }

        if (fup.getNombre() != null && fup.getNombre().length() > 150) {
            throw new IllegalArgumentException("El nombre excede los 150 caracteres.");
        }

        if (fup.getPrimerApellido() != null && fup.getPrimerApellido().length() > 150) {
            throw new IllegalArgumentException("El primer apellido excede los 150 caracteres.");
        }

        if (fup.getSegundoApellido() != null && fup.getSegundoApellido().length() > 150) {
            throw new IllegalArgumentException("El segundo apellido excede los 150 caracteres.");
        }

        if (fup.getQuincena() != null && fup.getQuincena().length() > 10) {
            throw new IllegalArgumentException("La quincena excede los 10 caracteres.");
        }

        // Validación de listas: no obligatorias, pero sí consistentes si están
        // presentes
        if (request.getMovimientosFupEntities() != null) {
            for (MovimientosFupEntity m : request.getMovimientosFupEntities()) {
                if (m.getDesde() != null && m.getHasta() != null && m.getDesde().compareTo(m.getHasta()) > 0) {
                    throw new IllegalArgumentException(
                            "En un movimiento, la fecha 'desde' no puede ser posterior a 'hasta'.");
                }
            }
        }

        if (request.getTipoMovimientoFupEntities() != null) {
            for (TipoMovimientoFupEntity tm : request.getTipoMovimientoFupEntities()) {
                if (tm.getDesde() != null && tm.getHasta() != null && tm.getDesde().compareTo(tm.getHasta()) > 0) {
                    throw new IllegalArgumentException(
                            "En tipo movimiento, la fecha 'desde' no puede ser posterior a 'hasta'.");
                }
            }
        }
    }

    public String leerArchivoFUP() {
        Resource resource = resourceLoader.getResource("classpath:reportes/FUP01.html");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            StringBuilder contenido = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                contenido.append(linea).append("\n");
            }

            // Mostrar el contenido leído en consola para depuración
            System.out.println("========== INICIO DEL ARCHIVO FUP01.html ==========");
            System.out.println(contenido.toString());
            System.out.println("=========== FIN DEL ARCHIVO FUP01.html =============");

            return contenido.toString();

        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo HTML", e);
        }
    }

    // Método que genera un archivo PDF del FUP (Formato Único Personal) y lo guarda
    // en la ruta especificada.
    // Recibe los datos del FUP (fupData) y la ruta destino donde se debe guardar el
    // PDF.
    public ResponseEntity<?> generaFupPDFEnRuta(FupData fupData, String rutaDestino) {
        try {

            // Se lee el archivo HTML base (plantilla con placeholders como
            // #NUMEROEMPLEADO#, #RFC#, etc.)
            String cuerpo = leerArchivoFUP();

            String pattern = "dd/MM/yyyy";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);

            // Reemplaza el marcador "#NUMEROEMPLEADO#" en la plantilla HTML con el ID del
            // empleado, convertido explícitamente a String.
            cuerpo = cuerpo.replaceAll("#NUMEROEMPLEADO#", fupData.getFup().getEmpleadoId().toString());

            // Inserta la región laboral a la que pertenece el empleado.
            cuerpo = cuerpo.replaceAll("#REGION#", fupData.getFup().getRegion());

            // Campo sin valor disponible actualmente, se marca como "N/A".
            cuerpo = cuerpo.replaceAll("#TIPOMOVIMIENTO#", "ALTA");

            // Reemplaza con el tipo de nómina del empleado (ej. Quincenal, Mensual).
            cuerpo = cuerpo.replaceAll("#TIPONOMINA#", fupData.getFup().getTipoNomina());

            // Campo no manejado actualmente, se marca como no disponible.
            cuerpo = cuerpo.replaceAll("#SEGUROSOCIAL#",
                    fupData.getFup().getNss() == null ? "" : fupData.getFup().getNss());

            // Inserta la fecha del documento FUP convertida a texto.
            cuerpo = cuerpo.replaceAll("#FECHA#",
                    fupData.getFup().getFecha() == null ? "" : simpleDateFormat.format(fupData.getFup().getFecha()));

            // Generar folio para el FUP y colocarlo en la plantilla
            String folioGenerado = folioService.generarFolio(TipoFolio.FUP.getId());
            cuerpo = cuerpo.replaceAll("#FOLIO#", folioGenerado);

            // Centro de trabajo nuevo asignado al empleado.
            cuerpo = cuerpo.replaceAll("#CENTROTRABAJO#", fupData.getFup().getNuevoCentroDeTrabajo());

            // RFC del empleado principal del FUP.
            cuerpo = cuerpo.replaceAll("#RFC#", fupData.getFup().getRfc());

            // Primer apellido del empleado.
            cuerpo = cuerpo.replaceAll("#PRIEMRAPELLIDO#", fupData.getFup().getPrimerApellido());

            // Segundo apellido del empleado.
            cuerpo = cuerpo.replaceAll("#SEGUNDOAPELLIDO#", fupData.getFup().getSegundoApellido());

            // Nombres del empleado.
            cuerpo = cuerpo.replaceAll("#NOMBRES#", fupData.getFup().getNombre());

            // Se inserta el RFC del primer sustituido como CURP. ⚠️ Podría ser un error si
            // se esperaba la CURP real.
            cuerpo = cuerpo.replaceAll("#CURP#", decodeCURP(fupData.getFup().getEmpleadoId()));

            // Género no disponible, se marca como "N/A".
            cuerpo = cuerpo.replaceAll("#SEXO#", decodeGenero(fupData.getFup().getEmpleadoId()));

            // ANTIGUEDAD
            cuerpo = cuerpo.replaceAll("#ANTIGUEDAD#",
                    fupData.getFup().getAntiguedad() != null ? fupData.getFup().getAntiguedad() : "");

            // Nivel académico no incluido en este modelo, también se marca como "N/A".
            cuerpo = cuerpo.replaceAll("#NIVELMAXPREPARACION#", fupData.getFup().getNivelMaximoDeEstudios() != null
                    ? fupData.getFup().getNivelMaximoDeEstudios()
                    : "");

            cuerpo = cuerpo.replaceAll("#QUINCENA#",
                    fupData.getFup().getQuincena() != null ? fupData.getFup().getQuincena() : "");

            // Reemplaza el marcador #NIVEL# con el valor del campo en minúsculas (si
            // existe)
            String nivelOriginal = fupData.getFup().getNivel();
            System.out.println("⚠️ Nivel desde entidad: " + nivelOriginal);

            String nivelEnMinusculas = (nivelOriginal != null) ? nivelOriginal.toLowerCase() : "";
            cuerpo = cuerpo.replaceAll("#NIVEL#", nivelEnMinusculas);

            // Concepto asociado a percepciones o deducciones del FUP.
            cuerpo = cuerpo.replaceAll("#CONCEPTO#",
                    fupData.getFup().getAsignacionPerciboReduccionConcepto() != null
                            ? fupData.getFup().getAsignacionPerciboReduccionConcepto()
                            : "");

            // Importe correspondiente al concepto anterior.
            cuerpo = cuerpo.replaceAll("#IMPORTE#",
                    fupData.getFup().getAsignacionPerciboReduccionImporte() != null
                            ? convertToNumberFormat(fupData.getFup().getAsignacionPerciboReduccionImporte())
                            : "");

            // Partida presupuestal de la compensación (entero convertido a string).
            cuerpo = cuerpo.replaceAll("#PARTIDA#",
                    fupData.getFup().getCompensacionPartida() != null
                            ? fupData.getFup().getCompensacionPartida().toString()
                            : "");

            // Total bruto asignado en compensación.
            cuerpo = cuerpo.replaceAll("#TOTAL#",
                    fupData.getFup().getCompensacionTotal() != null
                            ? convertToNumberFormat(fupData.getFup().getCompensacionTotal().toString())
                            : "");

            // Monto del impuesto aplicado a la compensación.
            cuerpo = cuerpo.replaceAll("#IMPUESTO#",
                    fupData.getFup().getCompensacionImpuesto() != null
                            ? convertToNumberFormat(fupData.getFup().getCompensacionImpuesto().toString())
                            : "");

            // Monto total a pagar al empleado.
            cuerpo = cuerpo.replaceAll("#TOTALPAGAR#",
                    fupData.getFup().getCompensacionTotalAPagar() != null
                            ? convertToNumberFormat(fupData.getFup().getCompensacionTotalAPagar().toString())
                            : "");

            // Fecha de inicio del periodo en que aplica la compensación.
            cuerpo = cuerpo.replaceAll("#DESDE#",
                    fupData.getFup().getCompensacionDesde() != null ? fupData.getFup().getCompensacionDesde().toString()
                            : "");

            // Fecha de fin del periodo de compensación.
            cuerpo = cuerpo.replaceAll("#HASTA#",
                    fupData.getFup().getCompensacionHasta() != null ? fupData.getFup().getCompensacionHasta().toString()
                            : "");

            // Observaciones finales del FUP, si las hubiera.
            cuerpo = cuerpo.replaceAll("#OBSERVACIONES#", fupData.getFup().getObservaciones());

            // Generar HTML para la tabla de movimientos
            String htmlMovimientos = generarHtmlMovimientos(fupData.getMovimientosFupEntities());

            // Sustituir el marcador del HTML
            cuerpo = cuerpo.replace("#CONTENIDO_MOVIMIENTOS#", htmlMovimientos);

            cuerpo = cuerpo.replaceAll("#LISTA_DOCUMENTOS#",
                    generalistaDocumentos(fupData.getFup().getEmpleadoId(), fupData.getFup().getIdTramiteEmpleado()));

            String htmlSustituidos = generarHtmlSustituidos(fupData.getSustituidoFupEntities());

            String htmlTipoMovimientos = generarHtmlTipoMovimientos(fupData.getTipoMovimientoFupEntities());

            String htmlRecursos = generarHtmlRecursos(fupData.getRecursoFupEntities());

            cuerpo = cuerpo.replace("#CONTENIDO_TIPO_MOVIMIENTOS#", htmlTipoMovimientos);
            cuerpo = cuerpo.replace("#CONTENIDO_SUSTITUIDOS#", htmlSustituidos);
            cuerpo = cuerpo.replace("#CONTENIDO_RECURSOS#", htmlRecursos);

            //guardaArchivo(cuerpo);

            String nombreArchivo = fupData.getFup().getRfc() + "_FUP.pdf";
            String pathCompleto = rutaDestino + "/" + nombreArchivo;

            /*Document document = new Document();
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(pathCompleto));

            // Registrar el pie de página
            writer.setPageEvent(new PieDePaginaTabla());

            document.open();
            XMLWorkerHelper.getInstance().parseXHtml(writer, document, new StringReader(cuerpo));
            document.close();*/

            // Ruta base fija
            // String rutaBase = "C:\\Users\\frank\\OneDrive\\Documentos\\DocumentosPDF";
            // Asegura que el directorio exista
            // Files.createDirectories(Paths.get(rutaBase));
            //String nombreArchivo = fupData.getFup().getRfc() + "_FUP.pdf";
            //String pathCompleto = rutaDestino + "/" + nombreArchivo;
            // String pathCompleto = rutaBase + File.separator + nombreArchivo;
            HtmlToPdfConverter converter = new HtmlToPdfConverter();
            converter.converter(cuerpo, pathCompleto);
            System.out.println("📄 HTML final antes de generar PDF:");
            //System.out.println(cuerpo);

            return ResponseEntity.ok("PDF generado exitosamente en: " + pathCompleto);

        } catch (Exception e) {
            // Si ocurre cualquier excepción (lectura de HTML, conversión a PDF, acceso a
            // disco, etc.), se captura aquí.

            // Se registra un log de error detallado para debugging, incluyendo el
            // stacktrace completo.
            log.error("Error al generar PDF para FUP: {}", e.getMessage(), e);

            // Se retorna una respuesta HTTP 500 con el mensaje de error al cliente o
            // consumidor del servicio.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al generar PDF del FUP: " + e.getMessage());
        }

    }

    public String generarHtmlMovimientos(List<MovimientosFupEntity> lista) {
        StringBuilder sb = new StringBuilder();

        if (lista != null && !lista.isEmpty()) {
            int flag = 1;
            for (MovimientosFupEntity m : lista) {
                sb.append("<tr>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getTipoMovimientoId()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getClaveFederal()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getPuesto()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getCat()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getDesde()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getHasta()).append("</td>");
                if (flag == 1) {
                    sb.append("<td rowspan=\"" + lista.size() + "\">#LISTA_DOCUMENTOS#</td>");
                }

                sb.append("</tr>\n");
                flag++;
            }
        } else {
            sb.append("<tr>");
            sb.append("<td style=\"vertical-align: top;\"></td>");
            sb.append("<td style=\"vertical-align: top;\"></td>");
            sb.append("<td style=\"vertical-align: top;\"></td>");
            sb.append("<td style=\"vertical-align: top;\"></td>");
            sb.append("<td style=\"vertical-align: top;\"></td>");
            sb.append("<td style=\"vertical-align: top;\"></td>");
            sb.append("<td rowspan=\"1\">#LISTA_DOCUMENTOS#</td>");

            sb.append("</tr>\n");
        }

        return sb.toString();
    }

    public String generarHtmlTipoMovimientos(List<TipoMovimientoFupEntity> lista) {

        StringBuilder sb = new StringBuilder();

        if (lista != null && !lista.isEmpty()) {

            for (TipoMovimientoFupEntity m : lista) {
                sb.append("<tr>");
                sb.append("<td>").append(m.getTipoMovimiento()).append("</td>");
                sb.append("<td>").append(m.getMotivoMovimiento()).append("</td>");
                sb.append("<td>").append(m.getCodigoPlaza()).append("</td>");

                sb.append("<td>").append(m.getUnidad() == null ? "" : m.getUnidad()).append("</td>");
                sb.append("<td>").append(m.getSubi()).append("</td>");
                sb.append("<td>").append(m.getClaveFederal()).append("</td>");
                sb.append("<td>").append(m.getHoras() == null ? "" : m.getHoras()).append("</td>");

                sb.append("<td>").append(m.getCodigo()).append("</td>");
                sb.append("<td>").append(m.getDesde()).append("</td>");
                sb.append("<td>").append(m.getHasta()).append("</td>");
                sb.append("</tr>\n");
            }
        } else {
            sb.append("<tr>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("</tr>\n");
        }

        return sb.toString();

    }

    public String generalistaDocumentos(Integer idEmpleado, Integer tramiteId) {
        ResponseEntity<?> response = documentosService.getListaDocumentosEmpleadoByIdTramite(idEmpleado, tramiteId);

        if (response.getStatusCode() == HttpStatus.OK) {

            List<DocumentosEmpleadoEntity> lstDocs = (List<DocumentosEmpleadoEntity>) response.getBody();

            StringBuilder sb = new StringBuilder();

            if (lstDocs != null && !lstDocs.isEmpty()) {

                sb.append("<table style=\"vertical-align: top;border: 0px; text-align: justify !important; font-size:8px !important\">");
                sb.append("<tr>");
                sb.append("<td style=\"border: 0px solid black; text-align: left; padding: 3px; vertical-align: top;\"><p style=\"text-align: justify !important; padding: 3px; font-size:8px !important\">");

                for (DocumentosEmpleadoEntity m : lstDocs) {

                    sb.append(decodeTipoDocumento(m.getTipoDocumentoId())).append("<br />");

                }
                sb.append("</p></td></tr>");
                sb.append("</table>");

            }

            return sb.toString();

        } else {

            return "";
        }

    }

    public String generarHtmlSustituidos(List<SustituidoFupEntity> lista) {
        StringBuilder sb = new StringBuilder();
        if (lista != null && !lista.isEmpty()) {
            for (SustituidoFupEntity s : lista) {
                sb.append("<tr>");
                sb.append("<td>").append(s.getNumeroEmpleado()).append("</td>");
                sb.append("<td>").append(s.getTipoNomina()).append("</td>");
                sb.append("<td>").append(s.getRfc()).append("</td>");
                sb.append("<td>").append(s.getCurp()).append("</td>");
                sb.append("<td>").append(s.getPrimerApellido()).append("</td>");
                sb.append("<td>").append(s.getSegundoApellido()).append("</td>");
                sb.append("<td>").append(s.getNombre()).append("</td>");
                sb.append("<td>").append(s.getMotivo()).append("</td>");
                sb.append("<td>").append(s.getDesde()).append("</td>");
                sb.append("<td>").append(s.getHasta()).append("</td>");
                sb.append("</tr>\n");
            }
        } else {
            sb.append("<tr>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("</tr>\n");
        }
        return sb.toString();
    }

    public String generarHtmlRecursos(List<RecursoFupEntity> lista) {
        StringBuilder sb = new StringBuilder();
        if (lista != null && !lista.isEmpty()) {
            for (RecursoFupEntity r : lista) {
                sb.append("<tr>");
                sb.append("<td>").append(r.getNumeroEmpleado()).append("</td>");
                sb.append("<td>").append(r.getTipoNomina()).append("</td>");
                sb.append("<td>").append(r.getRfc()).append("</td>");
                sb.append("<td>").append(r.getCurp()).append("</td>");
                sb.append("<td>").append(r.getPrimerApellido()).append("</td>");
                sb.append("<td>").append(r.getSegundoApellido()).append("</td>");
                sb.append("<td>").append(r.getNombre()).append("</td>");
                sb.append("<td>").append(r.getMotivo()).append("</td>");
                sb.append("<td>").append(r.getDesde()).append("</td>");
                sb.append("<td>").append(r.getHasta()).append("</td>");
                sb.append("</tr>\n");
            }
        } else {
            sb.append("<tr>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("<td></td>");
            sb.append("</tr>\n");
        }
        return sb.toString();
    }

    public List<FupData> obtenerListaFups() throws Exception {
        try {
            List<FupData> response = new ArrayList<>();

            List<FupEntity> fups = fupRepository.findAll();
            for (FupEntity fup : fups) {
                List<MovimientosFupEntity> movimientosFup = movimientosFupRepository.findAllByFupId(fup.getId());
                List<TipoMovimientoFupEntity> tipoMovimientoFup = tipoMovimientoFupRepository
                        .findAllByFupId(fup.getId());
                List<SustituidoFupEntity> sustituidoFup = sustituidoFupRepository.findAllByFupId(fup.getId());
                List<RecursoFupEntity> recursoFup = recursoFupRepository.findAllByFupId(fup.getId());

                FupData data = new FupData();

                data.setFup(fup);
                data.setMovimientosFupEntities(movimientosFup);
                data.setTipoMovimientoFupEntities(tipoMovimientoFup);
                data.setSustituidoFupEntities(sustituidoFup);
                data.setRecursoFupEntities(recursoFup);

                response.add(data);
            }
            return response;
        } catch (DataAccessException e) {
            log.error("Error al obtener la lista de Fups: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de Fups.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el metodo obtenerListaFups: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de Fups", e);
        }
    }

    public List<FupCortosProjection> obtenesListaFupsCortos() throws Exception {
        try {
            return fupRepository.findAllFupsCortos();
        } catch (DataAccessException e) {
            log.error("Error al obtener la lista de fups cortos: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de fups cortos", e);
        } catch (Exception e) {
            log.error("Error inesperado en el metodo obtenerListaFupsCortos: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de fups cortos", e);
        }
    }

    public ResponseEntity<?> obtenerFup(String rfc, Integer tramiteId) {
        try {
            FupData fup = new FupData();
            List<FupEntity> resulF = fupRepository.findByRfcAndIdTramiteEmpleado(rfc, tramiteId)
                    .orElseThrow(() -> new IllegalArgumentException("No se encontrò fup Asociado"));

            if (resulF.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Error al buscar el FUP solicitado.");
            } else {
                FupEntity fupResEntity = resulF.get(resulF.size() - 1);

                List<EmpleadoFupDTO> datosEmpleado = empleadoFupService.listarEmpleadosFupPorRFC(fupResEntity.getRfc());
                List<MovimientosFupEntity> movimientosFupEntities = movimientosFupRepository
                        .findAllByFupId(fupResEntity.getId());
                List<TipoMovimientoFupEntity> tipoMovimientoFupEntities = tipoMovimientoFupRepository
                        .findAllByFupId(fupResEntity.getId());
                List<SustituidoFupEntity> sustituidoFupEntities = sustituidoFupRepository
                        .findAllByFupId(fupResEntity.getId());
                List<RecursoFupEntity> recursoFupEntities = recursoFupRepository.findAllByFupId(fupResEntity.getId());
                List<FupPlazasNomina> fupPlazasEntities = fupPlazasNominaRepository
                        .findAllByFupId(fupResEntity.getId());

                /*
                 * fup.setId(fupResEntity.getId());
                 * fup.setFolio(fupResEntity.getId());
                 * fup.setRfc(fupResEntity.getRfc());
                 * fup.setAsignacionPerciboReduccionConcepto(fupResEntity.
                 * getAsignacionPerciboReduccionConcepto());
                 * fup.setAsignacionPerciboReduccionImporte(fupResEntity.
                 * getAsignacionPerciboReduccionImporte());
                 * fup.setCompensacionPartida(fupResEntity.getCompensacionPartida());
                 * fup.setCompensacionTotal(fupResEntity.getCompensacionTotal());
                 * fup.setCompensacionImpuesto(fupResEntity.getCompensacionImpuesto());
                 * fup.setCompensacionTotalAPagar(fupResEntity.getCompensacionTotalAPagar());
                 * fup.setCompensacionDesde(fupResEntity.getCompensacionDesde());
                 * fup.setCompensacionHasta(fupResEntity.getCompensacionHasta());
                 * fup.setObservaciones(fupResEntity.getObservaciones());
                 * fup.setFecha(fupResEntity.getFecha().toLocalDate());
                 * fup.setDescripcionPuestoOCategoria(fupResEntity.
                 * getDescripcionPuestoOCategoria());
                 * fup.setNuevoCentroDeTrabajo(fupResEntity.getNuevoCentroDeTrabajo());
                 * fup.setStatus(fupResEntity.getStatus());
                 * fup.setCumpleReglas(fupResEntity.getCumpleReglas());
                 * fup.setEmpleadoId(fupResEntity.getEmpleadoId());
                 * fup.setQuincena(fupResEntity.getQuincena());
                 * fup.setNombre(datosEmpleado.get(0).getNombre());
                 * fup.setPrimerApellido(datosEmpleado.get(0).getPrimerApellido());
                 * fup.setSegundoApellido(datosEmpleado.get(0).getSegundoApellido());
                 * fup.setNumeroEmpleado(datosEmpleado.get(0).getNumeroEmpleado());
                 * fup.setRegion(datosEmpleado.get(0).getRegion());
                 * fup.setTipoNomina(datosEmpleado.get(0).getTipoNomina());
                 * fup.setNumeroSeguroSocial(datosEmpleado.get(0).getNumeroSeguroSocial());
                 * fup.setCentroDeTrabajo(datosEmpleado.get(0).getCentroDeTrabajo());
                 * fup.setCurp(datosEmpleado.get(0).getCurp());
                 * fup.setSexo(datosEmpleado.get(0).getSexo());
                 * fup.setAntiguedad(datosEmpleado.get(0).getAntiguedad());
                 * fup.setNivelMaximoPreparacion(datosEmpleado.get(0).getNivelMaximoPreparacion(
                 * ));
                 */
                fup.setFup(fupResEntity);
                fup.setIdTramiteEmpleado(tramiteId);
                fup.setMovimientosFupEntities(movimientosFupEntities);
                fup.setTipoMovimientoFupEntities(tipoMovimientoFupEntities);
                fup.setSustituidoFupEntities(sustituidoFupEntities);
                fup.setRecursoFupEntities(recursoFupEntities);
                fup.setPlazasNominasFupEntities(fupPlazasEntities);

                return ResponseEntity.ok(fup);
            }
        } catch (Exception e) {
            log.error("Error inesperado en el metodo obtenerFup: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado al obtener el FUP");
        }
    }

    @Transactional
    public ResponseEntity<?> actualizarFup(final FupData request) {
        FupResponse responseMensaje = new FupResponse();
        FupData response = new FupData();

        try {
            log.info("=== Iniciando actualización del FUP ===");

            // 1) Validar request
            if (request == null || request.getFup() == null) {
                responseMensaje.setMensaje("El request o el FUP no pueden ser null");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseMensaje);
            }

            // 2) Cargar y actualizar FupEntity
            Optional<FupEntity> optFup = fupRepository.findById(request.getFup().getId());
            if (optFup.isEmpty()) {
                responseMensaje.setMensaje("No se encontró el FUP especificado");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseMensaje);
            }
            FupEntity fupR = optFup.get();
            actualizarDatosFup(fupR, request.getFup());
            fupRepository.saveAndFlush(fupR);
            response.setFup(fupR);

            // 3) Actualizar colecciones relacionadas
            if (request.getMovimientosFupEntities() != null && !request.getMovimientosFupEntities().isEmpty()) {
                for (MovimientosFupEntity movReq : request.getMovimientosFupEntities()) {
                    if (movReq.getIdMovimientos() != null) {
                        MovimientosFupEntity movDB = movimientosFupRepository.findById(movReq.getIdMovimientos())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                        "Movimiento FUP no encontrado: " + movReq.getIdMovimientos()));
                        actualizarMovimientosFup(movDB, movReq);
                        movimientosFupRepository.saveAndFlush(movDB);
                        response.getMovimientosFupEntities().add(movDB);
                    } else {
                        movReq.setFupId(fupR.getId());
                        response.getMovimientosFupEntities().add(movimientosFupRepository.save(movReq));
                    }
                }
            }

            if (request.getTipoMovimientoFupEntities() != null && !request.getTipoMovimientoFupEntities().isEmpty()) {
                for (TipoMovimientoFupEntity tmReq : request.getTipoMovimientoFupEntities()) {
                    if (tmReq.getIdTipoMovimientoFup() != null) {
                        TipoMovimientoFupEntity tmDB = tipoMovimientoFupRepository.findById(tmReq.getIdTipoMovimientoFup())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                        "TipoMovimientoFUP no encontrado: " + tmReq.getIdTipoMovimientoFup()));
                        actualizarTipoMovimientoFup(tmDB, tmReq);
                        tipoMovimientoFupRepository.saveAndFlush(tmDB);
                        response.getTipoMovimientoFupEntities().add(tmDB);
                    } else {
                        tmReq.setFupId(fupR.getId());
                        response.getTipoMovimientoFupEntities().add(tipoMovimientoFupRepository.save(tmReq));
                    }
                }
            }

            if (request.getSustituidoFupEntities() != null && !request.getSustituidoFupEntities().isEmpty()) {
                for (SustituidoFupEntity sReq : request.getSustituidoFupEntities()) {
                    if (sReq.getIdSustituido() != null) {
                        SustituidoFupEntity sDB = sustituidoFupRepository.findById(sReq.getIdSustituido())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                        "SustituidoFUP no encontrado: " + sReq.getIdSustituido()));
                        actualizarSustituidoFup(sDB, sReq);
                        sustituidoFupRepository.saveAndFlush(sDB);
                        response.getSustituidoFupEntities().add(sDB);
                    } else {
                        sReq.setFupId(fupR.getId());
                        response.getSustituidoFupEntities().add(sustituidoFupRepository.save(sReq));
                    }
                }
            }

            if (request.getPlazasNominasFupEntities() != null && !request.getPlazasNominasFupEntities().isEmpty()) {
                for (FupPlazasNomina pReq : request.getPlazasNominasFupEntities()) {
                    if (pReq.getIdPlazaNominaFup() != null) {
                        FupPlazasNomina pDB = fupPlazasNominaRepository.findById(pReq.getIdPlazaNominaFup())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                        "PlazaNominaFUP no encontrada: " + pReq.getIdPlazaNominaFup()));
                        actualizarFupPlazaNominas(pDB, pReq);
                        fupPlazasNominaRepository.saveAndFlush(pDB);
                        response.getPlazasNominasFupEntities().add(pDB);
                    } else {
                        pReq.setFupId(fupR.getId());
                        response.getPlazasNominasFupEntities().add(fupPlazasNominaRepository.save(pReq));
                    }
                }
            }

            if (request.getRecursoFupEntities() != null && !request.getRecursoFupEntities().isEmpty()) {
                for (RecursoFupEntity rReq : request.getRecursoFupEntities()) {
                    if (rReq.getIdRecurso() != null) {
                        RecursoFupEntity rDB = recursoFupRepository.findById(rReq.getIdRecurso())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                        "RecursoFUP no encontrado: " + rReq.getIdRecurso()));
                        actualizarRecursoFup(rDB, rReq);
                        recursoFupRepository.saveAndFlush(rDB);
                        response.getRecursoFupEntities().add(rDB);
                    } else {
                        rReq.setFupId(fupR.getId());
                        response.getRecursoFupEntities().add(recursoFupRepository.save(rReq));
                    }
                }
            }

            // 4) Generar o reemplazar el PDF
            TramiteEmpleadoEntity tramite = tramiteEmpleadoRepository
                    .findById(request.getIdTramiteEmpleado())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "No se encontró el trámite con ID: " + request.getIdTramiteEmpleado()));

            String folio = tramite.getFolio();
            String rfcLimpio = fupR.getRfc().toUpperCase().replaceAll("[^A-Z0-9]", "");

            Optional<DocumentosEmpleadoEntity> optDocExistente =
                    documentosEmpleadoRepository.findTopByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoIdOrderByIdDesc(
                            fupR.getEmpleadoId(),
                            request.getIdTramiteEmpleado(),
                            TipoDocumento.FUP.getId()
                    );

            Path rutaFinal;
            DocumentosEmpleadoEntity docEmpleado;

            if (optDocExistente.isPresent()) {
                // Reemplazar el archivo existente
                docEmpleado = optDocExistente.get();
                String rutaDoc = docEmpleado.getRutaDocumento();

                if (rutaDoc != null && !rutaDoc.isBlank()) {
                    Path rutaExistente = Paths.get(rutaDoc);
                    Files.createDirectories(rutaExistente.getParent());

                    Path carpeta = rutaExistente.getParent();
                    String temporal = rfcLimpio + "_FUP.pdf";
                    Path temporalPath = carpeta.resolve(temporal);

                    generaFupPDFEnRuta(request, carpeta.toString());
                    Files.move(temporalPath, rutaExistente, StandardCopyOption.REPLACE_EXISTING);
                    rutaFinal = rutaExistente;
                } else {
                    // Si no tiene ruta, generar nuevo PDF canónico
                    rutaFinal = generarYReemplazarPdf(request, folio, rfcLimpio);
                    docEmpleado.setRutaDocumento(rutaFinal.toString());
                }

                docEmpleado.setFechaActualizacion(new Date(System.currentTimeMillis()));
                documentosEmpleadoRepository.saveAndFlush(docEmpleado);
            } else {
                // ✅ Si no existe registro previo
                rutaFinal = generarYReemplazarPdf(request, folio, rfcLimpio);
                docEmpleado = upsertDocumentoFup(
                        fupR.getEmpleadoId(),
                        request.getIdTramiteEmpleado(),
                        rutaFinal
                );
                docEmpleado.setFechaCarga(new Date(System.currentTimeMillis()));
                docEmpleado.setFechaActualizacion(new Date(System.currentTimeMillis()));
                documentosEmpleadoRepository.saveAndFlush(docEmpleado);
            }

            log.info("Documento actualizado en: {}", docEmpleado.getRutaDocumento());
            response.setIdTramiteEmpleado(request.getIdTramiteEmpleado());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error inesperado en el método actualizarFup: {}", e.getMessage(), e);
            responseMensaje.setMensaje("Ocurrió un error inesperado al actualizar el FUP: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseMensaje);
        }
    }


    @Transactional
    public ResponseEntity<?> actualizarEstatusFup(RequestFupEstatus request) throws Exception {
        try {
            FupResponse response = new FupResponse();
            Integer resActu = 0;

            // if (request.getEstatus().equals(2) || request.getEstatus().equals(5)) {
            // if (asignacionCambiosEnPlazas(request.getId())) {
            // resActu = fupRepository.actualizarEstatusFup(request);
            // } else {
            // response.setMensaje("Error al realizar la operacion solicitada");
            // return
            // ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            // }
            //
            // } else {
            resActu = fupRepository.actualizarEstatusFup(request);
            // }

            if (resActu > 0) {
                response.setMensaje("Estatus de fup actualizado correctamente");
                return ResponseEntity.ok().body(response);
            } else {
                response.setMensaje("Error al actualizar el estatus del fup");
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            log.error("Error inesperado en el metodo actualizarEstatusFup: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al actualizar el estatus del fup");
        }
    }

    @Transactional
    public boolean asignacionCambiosEnPlazas(Long id) throws Exception {
        try {

            FupDatosPlazaDTO datosPlaza = mapToFupDatosPlaza(fupRepository.obtenerDatosPlaza(id));
            Integer actualizado = 0;

            switch (datosPlaza.getMovimientoTipoMovimientoId()) {
                case "1", "2":
                    actualizado = tabeSpRepository.actualizarEmpleadoPlaza(datosPlaza.getMovimientoClaveFederal(),
                            datosPlaza.getMovimientoPuesto(),
                            datosPlaza.getCat(),
                            datosPlaza.getEmpleadoId());
                    break;
                case "2A":
                    FupDatosNombreDTO datosNombre = mapToFupDatosNombreDTO(fupRepository.obtenerDatosNombre(id));

                    log.info("Informacion del objeto obtenido nombre: " + datosNombre.getNombre()
                            + " PrimerApellido: " + datosNombre.getPrimerApellido()
                            + " SegundoApellido: " + datosNombre.getSegundoApellido()
                            + " filiacionId: " + datosNombre.getFiliacionId());

                    actualizado = filiacionRepository.actualizarNombreByEmpleadoId(datosNombre);

                    break;
                case "2B":
                    FupDatosRfcDTO datosRfc = mapToDatosRfcDTO(fupRepository.obtenerDatosRfc(id));

                    log.info("informacion del objeto obtenido rfc: " + datosRfc.getRfc()
                            + " filiacionId: " + datosRfc.getFiliacionId());

                    actualizado = filiacionRepository.actualizarRfcByEmpleadoId(datosRfc);

                    break;
                case "9":
                    actualizado = tabeSpRepository.actualizarEmpleadoPlaza(datosPlaza.getMovimientoClaveFederal(),
                            datosPlaza.getMovimientoPuesto(),
                            datosPlaza.getCat(),
                            null);
                    break;
            }

            if (actualizado > 0) {
                return true;
            } else {
                return false;
            }

        } catch (Exception e) {
            log.error("Error al realizar los cambios en las plazas: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un errro inesperado al realizar los cambios autorizados");
        }
    }

    public FupDatosNombreDTO mapToFupDatosNombreDTO(FupDatosNombreProjection datosNombreProjection) {
        FupDatosNombreDTO datos = new FupDatosNombreDTO();

        datos.setNombre(datosNombreProjection.getNombre());
        datos.setPrimerApellido(datosNombreProjection.getPrimerApellido());
        datos.setSegundoApellido(datosNombreProjection.getSegundoApellido());
        datos.setFiliacionId(datosNombreProjection.getFiliacionId());

        return datos;
    }

    public FupDatosRfcDTO mapToDatosRfcDTO(FupDatosRfcProjection datosRfcProjection) {
        FupDatosRfcDTO datos = new FupDatosRfcDTO();

        datos.setRfc(datosRfcProjection.getRfc());
        datos.setFiliacionId(datosRfcProjection.getFiliacionId());

        return datos;
    }

    public FupDatosPlazaDTO mapToFupDatosPlaza(FupDatosPlazaProjection datosPlazaProjection) {
        FupDatosPlazaDTO datosPlaza = new FupDatosPlazaDTO();

        datosPlaza.setMovimientoPuesto(datosPlazaProjection.getMovimientoPuesto());
        datosPlaza.setMovimientoClaveFederal(datosPlazaProjection.getMovimientoClaveFederal());
        if (datosPlazaProjection.getMovimientoTipoMovimientoId().equals("2A")
                || datosPlazaProjection.getMovimientoTipoMovimientoId().equals("2B")) {
            datosPlaza.setMovimientoTipoMovimientoId(datosPlazaProjection.getMovimientoTipoMovimientoId());
        } else {
            datosPlaza.setMovimientoTipoMovimientoId(
                    datosPlazaProjection.getMovimientoTipoMovimientoId().substring(0, 1));
        }
        datosPlaza.setCat(datosPlazaProjection.getCat());
        datosPlaza.setEmpleadoId(datosPlazaProjection.getEmpleadoId());

        return datosPlaza;
    }

    public void actualizarDatosFup(FupEntity fup, FupEntity request) {
        fup.setRfc(request.getRfc());
        fup.setRegion(request.getRegion());
        fup.setTipoNomina(request.getTipoNomina());
        fup.setAsignacionPerciboReduccionConcepto(request.getAsignacionPerciboReduccionConcepto());
        fup.setAsignacionPerciboReduccionImporte(request.getAsignacionPerciboReduccionImporte());
        fup.setCompensacionPartida(request.getCompensacionPartida());
        fup.setCompensacionTotal(request.getCompensacionTotal());
        fup.setCompensacionImpuesto(request.getCompensacionImpuesto());
        fup.setCompensacionTotalAPagar(request.getCompensacionTotalAPagar());
        fup.setCompensacionDesde(request.getCompensacionDesde());
        fup.setCompensacionHasta(request.getCompensacionHasta());
        fup.setObservaciones(request.getObservaciones());
        fup.setFecha(request.getFecha());
        fup.setDescripcionPuestoOCategoria(request.getDescripcionPuestoOCategoria());
        fup.setNuevoCentroDeTrabajo(request.getNuevoCentroDeTrabajo());
        fup.setStatus(request.getStatus());
        fup.setCumpleReglas(request.getCumpleReglas());
        fup.setEmpleadoId(request.getEmpleadoId());
        fup.setQuincena(request.getQuincena());
        fup.setNombre(request.getNombre());
        fup.setPrimerApellido(request.getPrimerApellido());
        fup.setSegundoApellido(request.getSegundoApellido());
        fup.setNivel(request.getNivel()); // ✅ Nivel añadido correctamente
    }

    public void actualizarMovimientosFup(MovimientosFupEntity movimientosFup, MovimientosFupEntity request) {
        movimientosFup.setTipoMovimientoId(request.getTipoMovimientoId());
        movimientosFup.setClaveFederal(request.getClaveFederal());
        movimientosFup.setPuesto(request.getPuesto());
        movimientosFup.setCat(request.getCat());
        movimientosFup.setDesde(request.getDesde());
        movimientosFup.setHasta(request.getHasta());
        movimientosFup.setDocumentacionAnexa(request.getDocumentacionAnexa());
    }

    public void actualizarTipoMovimientoFup(TipoMovimientoFupEntity tipoMovimientoFup,
            TipoMovimientoFupEntity request) {
        tipoMovimientoFup.setTipoMovimiento(request.getTipoMovimiento());
        tipoMovimientoFup.setMotivoMovimiento(request.getMotivoMovimiento());
        tipoMovimientoFup.setCodigoPlaza(request.getCodigoPlaza());
        tipoMovimientoFup.setUnidad(request.getUnidad());
        tipoMovimientoFup.setSubi(request.getSubi());
        tipoMovimientoFup.setCodigo(request.getCodigo());
        tipoMovimientoFup.setClaveFederal(request.getClaveFederal());
        tipoMovimientoFup.setHoras(request.getHoras());
        tipoMovimientoFup.setDesde(request.getDesde());
        tipoMovimientoFup.setHasta(request.getHasta());
    }

    public void actualizarSustituidoFup(SustituidoFupEntity sustituidoFup, SustituidoFupEntity request) {
        sustituidoFup.setNumeroEmpleado(request.getNumeroEmpleado());
        sustituidoFup.setTipoNomina(request.getTipoNomina());
        sustituidoFup.setRfc(request.getRfc());
        sustituidoFup.setCurp(request.getCurp());
        sustituidoFup.setPrimerApellido(request.getPrimerApellido());
        sustituidoFup.setSegundoApellido(request.getSegundoApellido());
        sustituidoFup.setNombre(request.getNombre());
        sustituidoFup.setMotivo(request.getMotivo());
        sustituidoFup.setDesde(request.getDesde());
        sustituidoFup.setHasta(request.getHasta());
    }

    public void actualizarRecursoFup(RecursoFupEntity recursoFup, RecursoFupEntity request) {
        recursoFup.setNumeroEmpleado(request.getNumeroEmpleado());
        recursoFup.setTipoNomina(request.getTipoNomina());
        recursoFup.setRfc(request.getRfc());
        recursoFup.setCurp(request.getCurp());
        recursoFup.setPrimerApellido(request.getPrimerApellido());
        recursoFup.setSegundoApellido(request.getSegundoApellido());
        recursoFup.setNombre(request.getNombre());
        recursoFup.setMotivo(request.getMotivo());
        recursoFup.setDesde(request.getDesde());
        recursoFup.setHasta(request.getHasta());
    }

    public void actualizarFupPlazaNominas(FupPlazasNomina fupPlazaNomina, FupPlazasNomina request) {
        fupPlazaNomina.setHoras(request.getHoras());
        fupPlazaNomina.setCategoria(request.getCategoria());
        fupPlazaNomina.setHasta(request.getHasta());
        fupPlazaNomina.setNivel(request.getNivel());
        fupPlazaNomina.setDesde(request.getDesde());
        fupPlazaNomina.setPuesto(request.getPuesto());
        fupPlazaNomina.setClaveFederal(request.getClaveFederal());
    }

    /**
     * Devuelve una lista de opciones simuladas para un desplegable u otros
     * usos. Actualmente, las opciones son estáticas.
     *
     * @return Lista de objetos con las opciones disponibles.
     */
    public List<OptionDto> obtenerOpciones() {
        // Opciones simuladas
        return List.of(
                new OptionDto("1", "Docentes"),
                new OptionDto("2", "Personal de apoyo"));
    }

    /**
     * Valida un archivo recibido como parámetro. Verifica que el archivo no
     * esté vacío, sea de tipo PDF y no exceda el tamaño máximo permitido.
     *
     * @param file
     * @return indicando si la validación fue exitosa o si hubo algún error.
     */
    public ResponseEntity<?> validarArchivo(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("El archivo está vacío.");
            }

            // Validar tipo de archivo
            if (!file.getContentType().equalsIgnoreCase("application/pdf")) {
                return ResponseEntity.badRequest().body("El archivo debe ser un PDF.");
            }

            // Validar tamaño (Maximo 10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest().body("El archivo excede el tamaño máximo de 1 MB.");
            }

            return ResponseEntity.ok("El archivo es válido.");
        } catch (Exception e) {
            log.error("Error al validar el archivo: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar el archivo.");
        }
    }

    @Transactional(readOnly = true)
    public List<FupData> getDatosPlantillaByRFC(String rfc) {
        try {
            List<FupData> response = new ArrayList<>();
            List<FupEntity> fups = fupRepository.findByRfc(rfc);
            for (FupEntity fup : fups) {
                List<MovimientosFupEntity> movimientosFup = movimientosFupRepository.findAllByFupId(fup.getId());
                List<TipoMovimientoFupEntity> tipoMovimientoFup = tipoMovimientoFupRepository
                        .findAllByFupId(fup.getId());
                List<SustituidoFupEntity> sustituidoFup = sustituidoFupRepository.findAllByFupId(fup.getId());
                List<RecursoFupEntity> recursoFup = recursoFupRepository.findAllByFupId(fup.getId());

                FupData data = new FupData();
                data.setFup(fup);
                data.setMovimientosFupEntities(movimientosFup);
                data.setTipoMovimientoFupEntities(tipoMovimientoFup);
                data.setSustituidoFupEntities(sustituidoFup);
                data.setRecursoFupEntities(recursoFup);

                response.add(data);
            }
            return response;
        } catch (Exception e) {
            log.error("Error al obtener datos para la plantilla con RFC {}: {}", rfc, e.getMessage(), e);
            throw new RuntimeException("Error inesperado al obtener los datos de la plantilla por RFC", e);
        }
    }

    public String decodeTipoDocumento(Integer tipoDocumentoId) {
        TipoDocumentoEntity tipoDoc = tipoDocumentosService.obtenerTipoDocumentoPorID(tipoDocumentoId);
        return tipoDoc.getNombreDocumento();
    }

    public String decodeNivelMax(String id) {

        try {
            ResponseEntity<?> nivel = nivelMaximoEstudiosService.obtenerNivelMaximoEstudiosPorCodigo(id);
            NivelMaximoEstudiosEntity entity = (NivelMaximoEstudiosEntity) nivel.getBody();

            return entity.getEstudios();

        } catch (Exception e) {
            return "";
        }
    }

    public String decodeGenero(Integer empleadoId) {

        try {

            ResponseEntity<?> empleadoEntity = empleadoService.obtenerEmpleadoPorId(empleadoId);

            EmpleadoEntity empleado = (EmpleadoEntity) empleadoEntity.getBody();

            GeneroEntity genero = generoRepository.findById(empleado.getGeneroId())
                    .orElseThrow(() -> new IllegalArgumentException("no existe el genero en la base de datos"));

            return genero.getTipo();

        } catch (Exception e) {
            return "";
        }
    }

    public String decodeCURP(Integer empleadoId) {

        try {

            ResponseEntity<?> empleadoEntity = empleadoService.obtenerEmpleadoPorId(empleadoId);

            EmpleadoEntity empleado = (EmpleadoEntity) empleadoEntity.getBody();

            return empleado.getCURP();

        } catch (Exception e) {
            return "";
        }
    }

    public void deleteDataFup(PayloadDeleteFup deleteData) {

        if (deleteData.getTipoDatoFup() != null && deleteData.getTipoDatoFup() == MOVIMIENTOS) {// Movimineto

            movimientosFupRepository.deleteByIdAndFupId(deleteData.getFupId(), deleteData.getIdDatoFupSel());

        }
        if (deleteData.getTipoDatoFup() != null && deleteData.getTipoDatoFup() == TIPO_MOVIMIENTO) {// Tipo de
            // Movimineto

            tipoMovimientoRepository.deleteByIdAndFupId(deleteData.getFupId(), deleteData.getIdDatoFupSel());
        }

        if (deleteData.getTipoDatoFup() != null && deleteData.getTipoDatoFup() == SUSTITUIDOS) {// Sustituidos

            sustituidoFupRepository.deleteByIdAndFupId(deleteData.getFupId(), deleteData.getIdDatoFupSel());
        }

        if (deleteData.getTipoDatoFup() != null && deleteData.getTipoDatoFup() == RECURSOS) {// Recursos

            recursoFupRepository.deleteByIdAndFupId(deleteData.getFupId(), deleteData.getIdDatoFupSel());
        }

    }

    private String convertToNumberFormat(String str) {

        NumberFormat formatoNumero = NumberFormat.getNumberInstance(new Locale("es_MX"));

        if (esEntero(str)) {
            Integer i = Integer.parseInt(str);
            str = "\\$" + formatoNumero.format(i);

        } else if (esFlotante(str)) {
            Double d = Double.parseDouble(str);
            str = "\\$" + formatoNumero.format(d);
        }

        return str;

    }

    public boolean esEntero(String valor) {
        try {
            Integer.parseInt(valor);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public boolean esFlotante(String valor) {
        try {
            Double.parseDouble(valor);
            return valor.contains(".") || valor.contains("e") || valor.contains("E"); // Para evitar confundir con
                                                                                      // enteros
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // FupService.java

    /** Nombre canónico del archivo FUP (estable y determinista). */
    private String nombreArchivoFup(String folio, String rfcLimpio) {
        return String.format("%s_%s__FUP.pdf", folio, rfcLimpio);
    }

    /** Carpeta destino: usa la ruta base global configurada (sin subcarpetas). */
    private Path carpetaDestinoFup() throws IOException {
        Path carpeta = Paths.get(BASE_STORAGE_PATH);
        Files.createDirectories(carpeta);
        return carpeta;
    }

    /** Resuelve ruta final del PDF a partir de folio + RFC. */
    private Path rutaFinalFup(String folio, String rfcLimpio) throws IOException {
        return carpetaDestinoFup().resolve(nombreArchivoFup(folio, rfcLimpio));
    }

    /**
     * Genera el PDF a una ruta temporal (RFC_FUP.pdf) y lo mueve/renombra a la ruta final,
     * con REPLACE_EXISTING para reemplazar el archivo si ya existía.
     * Devuelve la ruta final.
     */
    private Path generarYReemplazarPdf(FupData request, String folio, String rfcLimpio) throws IOException {
        // 1) Generar al nombre temporal (RFC_FUP.pdf) dentro de la carpeta destino
        Path carpeta = carpetaDestinoFup();
        String temporal = rfcLimpio + "_FUP.pdf";
        Path temporalPath = carpeta.resolve(temporal);
        generaFupPDFEnRuta(request, carpeta.toString()); // genera temporal

        // 2) Mover/renombrar a nombre definitivo usando REPLACE_EXISTING
        Path destinoFinal = rutaFinalFup(folio, rfcLimpio);
        Files.move(temporalPath, destinoFinal, StandardCopyOption.REPLACE_EXISTING);
        return destinoFinal;
    }

    /**
     * Upsert del registro en documentos_empleado:
     * - Si existe, actualiza ruta/fecha y conserva el MISMO id (no duplica).
     * - Si no existe, crea uno nuevo (esto solo ocurrirá en el primer guardado).
     */
    private DocumentosEmpleadoEntity upsertDocumentoFup(
            Integer empleadoId,
            Integer tramiteId,
            Path rutaFinal
    ) {
        DocumentosEmpleadoEntity doc = documentosEmpleadoRepository
                .findFirstByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoId(
                        empleadoId, tramiteId, TipoDocumento.FUP.getId()
                )
                .orElseGet(DocumentosEmpleadoEntity::new);

        doc.setIdRegistroEmpleado(empleadoId);
        doc.setIdTramiteEmpleado(tramiteId);
        doc.setTipoDocumentoId(TipoDocumento.FUP.getId());
        doc.setRutaDocumento(rutaFinal.toString());
        doc.setFechaCarga(new java.sql.Date(System.currentTimeMillis()));

        return documentosEmpleadoRepository.save(doc);
    }


}

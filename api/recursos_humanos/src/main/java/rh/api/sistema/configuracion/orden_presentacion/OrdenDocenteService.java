package rh.api.sistema.configuracion.orden_presentacion;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.bind.annotation.RequestBody;
import rh.api.sistema.configuracion.constantes.ParametrosSistema;
import rh.api.sistema.configuracion.constantes.TipoFolio;
import rh.api.sistema.folios.FolioService;
import rh.core.persistence.model.TramiteEmpleadoEntity;
import rh.core.persistence.repository.TramiteEmpleadoRepository;
import rh.core.persistence.model.DocumentosEmpleadoEntity;
import rh.core.persistence.model.ParametrosSistemaEntity;
import rh.core.persistence.repository.DocumentosEmpleadoRepository;
import rh.core.persistence.repository.ParametrosSistemaRepository;
import rh.core.utils.HtmlToPdfConverter;

@Service
@Slf4j
public class OrdenDocenteService {

    private final OrdenDocenteRepository ordenDocenteRepository;

    @Autowired
    FolioService folioService;

    @Autowired
    private TeDocsRepository teDocsRepository;

    @Autowired
    private TramiteEmpleadoRepository tramiteEmpleadoRepository;

    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private DocumentosEmpleadoRepository documentosEmpleadoRepository;

    @Autowired
    private ParametrosSistemaRepository parametrosSistemaRepository;

    @Value("${documentos.ruta-base}")
    private String rutaBaseDocumentos;

    @Autowired
    public OrdenDocenteService(OrdenDocenteRepository ordenDocenteRepository) {
        this.ordenDocenteRepository = ordenDocenteRepository;
    }

    @Transactional
    public ResponseEntity<?> guardarOrdenDocente(OrdenDocente orden) {
        try {
            // 1) Validar trámite
            if (orden.getIdTramiteEmpleado() == null) {
                return ResponseEntity.badRequest()
                        .body("Se requiere un ID válido del trámite para guardar la orden.");
            }
            var optTram = tramiteEmpleadoRepository.findById(orden.getIdTramiteEmpleado());
            if (optTram.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No se encontró el trámite empleado con el ID proporcionado.");
            }
            TramiteEmpleadoEntity tramite = optTram.get();

            // 2) Evitar duplicados
            boolean existe = ordenDocenteRepository
                    .existsByRfcAndIdTramiteEmpleado(orden.getRfc(), tramite.getId());
            if (existe) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Ya existe una orden docente para este RFC y trámite.");
            }

            // 3) Guardar la entidad
            orden.setIdTramiteEmpleado(tramite.getId());
            ordenDocenteRepository.saveAndFlush(orden);

            // 4) Generar folio y nombre de archivo
            String folio = folioService.generarFolio(TipoFolio.ORDEN_PRESENTACION.getId());
            String nombreArchivo = folio + "_"
                    + orden.getRfc()
                    + "__ORDENPRESENTACION.pdf";

            // 5) Generar el PDF (en ruta temporal bajo rutaBaseDocumentos)
            String tempPath;
            if (Boolean.TRUE.equals(orden.getHasNombramiento())) {
                tempPath = generarPdfConNombramiento(orden);
            } else {
                tempPath = generarPdfSinNombramiento(orden);
            }

            // 6) Construir carpeta por empleado
            Integer idEmp = tramite.getIdEmpleado().getIdNumeroEmpleado();
            File carpeta = Paths.get(rutaBaseDocumentos,
                    "documentos_filiacion",
                    "registro_empleado_" + idEmp)
                    .toFile();
            if (!carpeta.exists())
                carpeta.mkdirs();

            // 7) Mover/renombrar el PDF a la carpeta de empleado con el nuevo nombre
            File origen = new File(tempPath);
            File destino = new File(carpeta, nombreArchivo);
            if (!origen.getAbsolutePath().equals(destino.getAbsolutePath())) {
                origen.renameTo(destino);
            }

            // 8) Registrar en documentos_empleado
            DocumentosEmpleadoEntity doc = new DocumentosEmpleadoEntity();
            doc.setIdRegistroEmpleado(idEmp);
            doc.setIdTramiteEmpleado(tramite.getId());
            doc.setTipoDocumentoId(
                    Boolean.TRUE.equals(orden.getHasNombramiento())
                            ? 17
                            : 18);
            doc.setRutaDocumento(destino.getAbsolutePath());
            doc.setFechaCarga(new java.sql.Date(System.currentTimeMillis()));
            doc.setValidado(false);
            doc.setUsuarioId(null);
            doc.setFechaValidacion(null);
            documentosEmpleadoRepository.save(doc);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Orden docente guardada con éxito",
                    "path", destino.getAbsolutePath()));

        } catch (Exception ex) {
            log.error("Error al guardar la orden docente: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al guardar la orden docente: " + ex.getMessage());
        }
    }

    @Transactional
    public ResponseEntity<?> putOrdenDocente(@Valid @RequestBody OrdenDocente ordenDocente) {
        try {
            // 1. Validación inicial
            if (ordenDocente.getRfc() == null || ordenDocente.getIdTramiteEmpleado() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Se requiere el RFC y el ID de trámite para actualizar.");
            }

            // 2. Obtener trámite real
            TramiteEmpleadoEntity tramite = tramiteEmpleadoRepository
                    .findById(ordenDocente.getIdTramiteEmpleado())
                    .orElseThrow(() -> new NoSuchElementException("No se encontró el trámite proporcionado"));

            // 3. Buscar la orden existente
            OrdenDocente existente = ordenDocenteRepository
                    .findByRfcAndIdTramiteEmpleado(ordenDocente.getRfc(), ordenDocente.getIdTramiteEmpleado())
                    .orElseThrow(() -> new NoSuchElementException("No existe orden docente para ese RFC y trámite"));

            // 4. Actualizar campos sobre la entidad persistente
            existente.setCategoria(ordenDocente.getCategoria());
            existente.setCicloEscolar(ordenDocente.getCicloEscolar());
            existente.setClaveCT(ordenDocente.getClaveCT());
            existente.setClavePresupuestal(ordenDocente.getClavePresupuestal());
            existente.setConvocatoria(ordenDocente.getConvocatoria());
            existente.setDerivadoDel(ordenDocente.getDerivadoDel());
            existente.setDirector(ordenDocente.getDirector());
            existente.setEfectos(ordenDocente.getEfectos());
            existente.setFecha(ordenDocente.getFecha());
            existente.setFechaRegistro(ordenDocente.getFechaRegistro());
            existente.setForma(ordenDocente.getForma());
            existente.setFundamento(ordenDocente.getFundamento());
            existente.setLocalidad(ordenDocente.getLocalidad());
            existente.setMotivo(ordenDocente.getMotivo());
            existente.setMotivoRecurso(ordenDocente.getMotivoRecurso());
            existente.setMotivoSustitucion(ordenDocente.getMotivoSustitucion());
            existente.setMunicipio(ordenDocente.getMunicipio());
            existente.setNivel(ordenDocente.getNivel());
            existente.setNombramiento(ordenDocente.getNombramiento());
            existente.setNombreDocente(ordenDocente.getNombreDocente());
            existente.setNombreFavor(ordenDocente.getNombreFavor());
            existente.setNombreNuevoCT(toCapitalCase(ordenDocente.getNombreNuevoCT()));
            existente.setNuevoCentroTrabajo(ordenDocente.getNuevoCentroTrabajo());
            existente.setNuevoCT(ordenDocente.getNuevoCT());
            existente.setObservaciones(ordenDocente.getObservaciones());
            existente.setOrigen(ordenDocente.getOrigen());
            existente.setOrigenVacante(ordenDocente.getOrigenVacante());
            existente.setPresente(ordenDocente.getPresente());
            existente.setProceso(ordenDocente.getProceso());
            existente.setRecurso(ordenDocente.getRecurso());
            existente.setRegion(ordenDocente.getRegion());
            existente.setSustituyeA(ordenDocente.getSustituyeA());
            existente.setSustituye(ordenDocente.getSustituye());
            existente.setTitularVacante(ordenDocente.getTitularVacante());
            existente.setZona(ordenDocente.getZona());
            existente.setHasNombramiento(ordenDocente.getHasNombramiento());
            existente.setMotivo1(ordenDocente.getMotivo1());
            existente.setMotivo2(ordenDocente.getMotivo2());
            existente.setCentroTrabajoProcedencia(ordenDocente.getCentroTrabajoProcedencia());
            existente.setAutoridadSuperior(ordenDocente.getAutoridadSuperior());

            ordenDocenteRepository.saveAndFlush(existente);

            // 5. Preparar carpeta del empleado
            int empleadoId = tramite.getIdEmpleado().getIdNumeroEmpleado();
            String carpetaEmpleado = Paths
                    .get(rutaBaseDocumentos, "registro_empleado_" + empleadoId)
                    .toString();
            new File(carpetaEmpleado).mkdirs();

            // 6. Recuperar registro de documentos_empleado existente
            int tipoDoc = Boolean.TRUE.equals(existente.getHasNombramiento()) ? 17 : 18;
            DocumentosEmpleadoEntity doc = documentosEmpleadoRepository
                    .findByIdTramiteEmpleadoAndTipoDocumentoId(tramite.getId(), tipoDoc)
                    .orElseThrow(() -> new IllegalStateException("No existe documento para actualizar"));

            // 7. Extraer folio del nombre del archivo antiguo
            String archivoAntiguo = Paths.get(doc.getRutaDocumento()).getFileName().toString();
            String folioPdf = archivoAntiguo.substring(0, archivoAntiguo.indexOf("_"));

            // 8. Definir nueva ruta usando el MISMO folio
            String nombreNuevo = folioPdf + "_" + existente.getRfc() + "_ORDENPRESENTACION.pdf";
            String rutaFinal = Paths.get(carpetaEmpleado, nombreNuevo).toString();

            // 9. Regenerar el PDF (sin volver a generar folio)
            String plantilla = Boolean.TRUE.equals(existente.getHasNombramiento())
                    ? "classpath:reportes/OrdernPresentacion57.html"
                    : "classpath:reportes/OrdernPresentacion14.html";
            String cuerpo = leerArchivoOrdenPresentacion(plantilla);

            new HtmlToPdfConverter().converter(cuerpo, rutaFinal);

            // 10. Actualizar registro en documentos_empleado
            doc.setRutaDocumento(rutaFinal);
            doc.setFechaCarga(new java.sql.Date(System.currentTimeMillis()));
            documentosEmpleadoRepository.save(doc);

            // 11. Respuesta exitosa
            Map<String, String> response = Map.of(
                    "mensaje", "Orden docente actualizada y PDF regenerado (folio: " + folioPdf + ")",
                    "path", rutaFinal);
            return ResponseEntity.ok(response);

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            log.error("Error al actualizar la orden docente", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al actualizar orden: " + e.getMessage());
        }
    }

    @Transactional
    public ResponseEntity<?> deleteRegistroOrden(String rfc, Integer idTramiteEmpleado) {
        try {
            OrdenDocente orden = ordenDocenteRepository
                    .findByRfcAndIdTramiteEmpleado(rfc, idTramiteEmpleado)
                    .orElseThrow(() -> new NoSuchElementException(
                            "No se encontró un registro de orden docente para el RFC y trámite proporcionados."));
            ordenDocenteRepository.delete(orden);

            return ResponseEntity
                    .ok(Map.of("mensaje", "El registro de la orden docente ha sido eliminado correctamente."));

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            log.error("Error al eliminar el registro de la orden docente: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrió un error al eliminar el registro de la orden: " + e.getMessage());
        }
    }

    public String leerArchivoOrdenPresentacion(String pathFile) {
        Resource resource = resourceLoader.getResource(pathFile);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder contenido = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                contenido.append(linea).append("\n");
            }
            return contenido.toString();
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo HTML", e);
        }
    }

    public String generarPdfSinNombramiento(OrdenDocente orden) throws Exception {
        // Cargar HTML como recurso desde el classpat
        String cuerpo = leerArchivoOrdenPresentacion("classpath:reportes/OrdernPresentacion14.html");

        // 2. Reemplazar datos en la plantilla
        String pattern = "dd/MM/yyyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);

        String fecha = simpleDateFormat.format(new Date());

        String folio = folioService.generarFolio(TipoFolio.ORDEN_PRESENTACION.getId());

        String nombreParametro = parametrosSistemaRepository.findById(13)
                .map(ParametrosSistemaEntity::getValor_parametro)
                .orElse("");

        String puestoParametro = parametrosSistemaRepository.findById(14)
                .map(ParametrosSistemaEntity::getValor_parametro)
                .orElse("");

        // Remplazar datos en la plantilla
        cuerpo = cuerpo.replaceAll("#fecha#", convertirFechaEnLetras(fecha));
        cuerpo = cuerpo.replaceAll("#presente#", orden.getPresente() != null ? orden.getPresente() : "");
        cuerpo = cuerpo.replaceAll("#nivel#", orden.getNivel() != null ? orden.getNivel() : "");
        cuerpo = cuerpo.replaceAll("#forma#", orden.getForma() != null ? orden.getForma() : "");
        cuerpo = cuerpo.replaceAll("#categoria#", orden.getCategoria());

        cuerpo = cuerpo.replaceAll("#folio#", folio);

        cuerpo = cuerpo.replaceAll("#proceso#", orden.getProceso() != null ? orden.getProceso() : "");
        cuerpo = cuerpo.replaceAll("#cicloEscolar#", orden.getCicloEscolar() != null ? orden.getCicloEscolar() : "");

        cuerpo = cuerpo.replaceAll("#clavePresupuestal#",
                orden.getClavePresupuestal() != null ? orden.getClavePresupuestal() : "");
        cuerpo = cuerpo.replaceAll("#nuevoCentroTrabajo#", orden.getClaveCT() != null ? orden.getClaveCT() : "");
        cuerpo = cuerpo.replaceAll("#efectos#", orden.getEfectos() != null ? orden.getEfectos() : "");
        cuerpo = cuerpo.replaceAll("#region#", orden.getRegion() != null ? orden.getRegion() : "");
        cuerpo = cuerpo.replaceAll("#zona#", orden.getZona() != null ? orden.getZona() : "");
        cuerpo = cuerpo.replaceAll("#nuevoCT#",
                orden.getNombreNuevoCT() != null ? toCapitalCase(orden.getNombreNuevoCT()) : "");
        cuerpo = cuerpo.replaceAll("#localidad#", orden.getLocalidad() != null ? orden.getLocalidad() : "");
        cuerpo = cuerpo.replaceAll("#municipio#", orden.getMunicipio() != null ? orden.getMunicipio() : "");
        cuerpo = cuerpo.replaceAll("#autoridadSuperior#",
                orden.getAutoridadSuperior() != null ? orden.getAutoridadSuperior() : "");
        cuerpo = cuerpo.replaceAll("#ClaveCTProcedencia#",
                (orden.getCentroTrabajoProcedencia() != null && !orden.getCentroTrabajoProcedencia().trim().equals(""))
                        ? "<strong>Centro de Trabajo de Procedencia:</strong>" + orden.getCentroTrabajoProcedencia()
                                + "<br/>"
                        : "");

        cuerpo = cuerpo.replaceAll("#derivadoDel#", orden.getDerivadoDel() != null ? orden.getDerivadoDel() : "");
        cuerpo = cuerpo.replaceAll("#observaciones#", orden.getObservaciones() != null ? orden.getObservaciones() : "");

        cuerpo = cuerpo.replaceAll("#recurso#", orden.getRecurso() != null ? orden.getRecurso() : "");
        cuerpo = cuerpo.replaceAll("#sustituye#", orden.getSustituye() != null ? orden.getSustituye() : "");
        cuerpo = cuerpo.replaceAll("#motivo1#", orden.getMotivo1() != null ? orden.getMotivo1() : "");
        cuerpo = cuerpo.replaceAll("#motivo2#", orden.getMotivo2() != null ? orden.getMotivo2() : "");
        cuerpo = cuerpo.replaceAll("#director#", orden.getDirector() != null ? orden.getDirector() : "");
        cuerpo = cuerpo.replaceAll("#nombreParametro#", nombreParametro);
        cuerpo = cuerpo.replaceAll("#puestoParametro#", puestoParametro);

        // 3. Crear carpeta si no existe
        File carpeta = new File(rutaBaseDocumentos);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        // 4. Crear nombre y ruta del archivo
        String nombreArchivo = orden.getRfc() + "_ORDENPRESENTACION.pdf";
        String rutaFinal = Paths.get(rutaBaseDocumentos, nombreArchivo).toString();

        // 5. Convertir HTML a PDF
        HtmlToPdfConverter converter = new HtmlToPdfConverter();
        converter.converter(cuerpo, rutaFinal);

        return rutaFinal;
    }

    public String convertirFechaEnLetras(String fechaInicial) {
        try {

            DateTimeFormatter formatterEntrada = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            // Parseamos el String a LocalDate
            LocalDate fecha = LocalDate.parse(fechaInicial, formatterEntrada);

            // Formateador de salida con formato mexicano
            DateTimeFormatter formatterSalida = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy",
                    new Locale("es", "MX"));

            // Formateamos la fecha
            String fechaFormateada = fecha.format(formatterSalida);

            return fechaFormateada;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String generarPdfConNombramiento(OrdenDocente orden) throws Exception {
        // Cargar HTML desde el classpath
        String cuerpo = leerArchivoOrdenPresentacion("classpath:reportes/OrdernPresentacion57.html");

        String pattern = "dd/MM/yyyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);

        String fecha = simpleDateFormat.format(new Date());

        String folio = folioService.generarFolio(TipoFolio.ORDEN_PRESENTACION.getId());

        String nombreParametro = parametrosSistemaRepository.findById(ParametrosSistema.PERSONA_AUTORIZA_ORDEN.getId())
                .map(ParametrosSistemaEntity::getValor_parametro)
                .orElse("");

        String puestoParametro = parametrosSistemaRepository.findById(ParametrosSistema.PUESTO_AUTORIZA_ORDEN.getId())
                .map(ParametrosSistemaEntity::getValor_parametro)
                .orElse("");

        // Remplazar datos en la plantilla
        cuerpo = cuerpo.replaceAll("#fecha#", convertirFechaEnLetras(fecha));
        cuerpo = cuerpo.replaceAll("#folio#", folio);
        cuerpo = cuerpo.replaceAll("#cicloEscolar#", orden.getCicloEscolar() != null ? orden.getCicloEscolar() : "");
        cuerpo = cuerpo.replaceAll("#nombramiento#", orden.getNombramiento() != null ? orden.getNombramiento() : "");
        cuerpo = cuerpo.replaceAll("#motivo#", orden.getMotivo() != null ? orden.getMotivo() : "");
        cuerpo = cuerpo.replaceAll("#nivel#", orden.getNivel() != null ? orden.getNivel() : "");
        cuerpo = cuerpo.replaceAll("#nombreFavor#", orden.getNombreFavor() != null ? orden.getNombreFavor() : "");
        cuerpo = cuerpo.replaceAll("#convocatoria#", orden.getConvocatoria() != null ? orden.getConvocatoria() : "");
        cuerpo = cuerpo.replaceAll("#origenVacante#", orden.getOrigenVacante() != null ? orden.getOrigenVacante() : "");
        cuerpo = cuerpo.replaceAll("#titularVacante#",
                orden.getTitularVacante() != null ? orden.getTitularVacante() : "");
        cuerpo = cuerpo.replaceAll("#director#", orden.getDirector() != null ? orden.getDirector() : "");
        cuerpo = cuerpo.replaceAll("#fundamento#", orden.getFundamento() != null ? orden.getFundamento() : "");
        cuerpo = cuerpo.replaceAll("#textoEncabezado#",
                orden.getTextoEncabezado() != null ? orden.getTextoEncabezado() : "");
        cuerpo = cuerpo.replaceAll("#nombreParametro#", nombreParametro);
        cuerpo = cuerpo.replaceAll("#puestoParametro#", puestoParametro);

        // Asegurarse que la carpeta exista
        File carpeta = new File(rutaBaseDocumentos);
        if (!carpeta.exists())
            carpeta.mkdirs();

        // Definir nombre y ruta
        String nombreArchivo = orden.getRfc() + "_ORDENPRESENTACION.pdf";
        String rutaFinal = Paths.get(rutaBaseDocumentos, nombreArchivo).toString();

        // Convertir a PDF
        HtmlToPdfConverter converter = new HtmlToPdfConverter();
        converter.converter(cuerpo, rutaFinal);

        return rutaFinal;
    }

    public String toCapitalCase(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        String[] words = input.toLowerCase().split("\\s+");
        StringBuilder capitalized = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                capitalized.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return capitalized.toString().trim();
    }

    @Transactional(readOnly = true)
    public OrdenDocente getOrdenByRfcAndIdTramiteEmpleado(String rfc, Integer idTramiteEmpleado) {
        return ordenDocenteRepository.findTopByRfcAndIdTramiteEmpleadoOrderByIdOrdenDocenteDesc(rfc, idTramiteEmpleado)
                .orElseThrow(() -> new RuntimeException("No se encontró ninguna orden para el RFC: " + rfc));
    }
}

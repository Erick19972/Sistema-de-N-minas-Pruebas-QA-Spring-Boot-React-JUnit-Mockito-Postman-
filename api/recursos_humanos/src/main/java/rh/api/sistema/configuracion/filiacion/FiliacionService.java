package rh.api.sistema.configuracion.filiacion;

import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rh.api.sistema.configuracion.catalogos.parametros_sistema.ParametrosSistemaService;
import rh.api.sistema.configuracion.constantes.ParametrosSistema;
import rh.api.sistema.configuracion.constantes.TipoDocumento;
import rh.api.sistema.configuracion.constantes.TipoFolio;
import rh.api.sistema.configuracion.constantes.TipoTramite;
import rh.api.sistema.configuracion.empleado.EmpleadoService;
import rh.api.sistema.configuracion.filiacion.Dtos.RespuestaFiliacionDTO;
import rh.api.sistema.configuracion.personas.PersonaService;
import rh.api.sistema.configuracion.tramiteEmpleado.TramiteEmpleadoService;
import rh.api.sistema.configuracion.tramiteEmpleado.TramiteRequest;
import rh.api.sistema.folios.FolioService;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.*;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import rh.core.utils.HtmlToPdfConverter;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.function.BiConsumer;

@Service
@Slf4j
public class FiliacionService {

    private static final String DEFAULT_DOC_PATH = "/home/flolop/Documents/Flolop Documentos/siapsez/siapsez/rh/api/recursos_humanos/docs/";
    private static final String JASPER_TEMPLATE_PATH = "classpath:reportes/ReporteFiliacion3.jrxml";

    @Value("${documentos.ruta-base}")
    private String BASE_STORAGE_PATH;

    @Autowired
    private DocumentosEmpleadoRepository documentosEmpleadoRepository;

    @Autowired
    private FiliacionRepository filiacionRepository;

    @Autowired
    private TEFiliacionRepository teFiliacionRepository;

    @Autowired
    private DocsFIliacionRepository docsFiliacionRepository;

    @Autowired
    private ParametrosSistemaService parametrossistemaservice;

    @Autowired
    private TipoCatalogoEstadosRepository tipoCatalogoEstadosRepository;

    @Autowired
    private TipoCatalogoMunicipiosRepository tipoCatalogoMunicipiosRepository;

    @Autowired
    private EstadoCivilRepository estadoCivilRepository;

    @Autowired
    private EmpleadoService empleadoService;

    @Autowired
    private PersonaService personaService;

    @Autowired
    private TramiteEmpleadoService tramiteEmpleadoService;

    @Autowired
    private FolioService folioService;

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private TramiteEmpleadoRepository tramiteEmpleadoRepository;

    private final ResourceLoader resourceLoader;

    public FiliacionService(TEFiliacionRepository teFiliacionRepository,
            DocsFIliacionRepository docsFiliacionRepository,
            ResourceLoader resourceLoader) {
        this.teFiliacionRepository = teFiliacionRepository;
        this.docsFiliacionRepository = docsFiliacionRepository;
        this.resourceLoader = resourceLoader;
    }

    @Transactional
    public FiliacionEmpleado guardarFiliacionEmpleado(final FiliacionEmpleado request) {

        // FiliacionEmpleado response = new FiliacionEmpleado();

        try {
            FiliacionEntity resultFiliacion = guardarFiliacion(request.getFiliacionEntity());

            request.getEmpleado().setFiliacionId(resultFiliacion.getId());

            // if (resultFiliacion.getId() != null) {
            // response.setFiliacionEntity(resultFiliacion);
            // }

            // EmpleadoEntity resultEmpleado =
            // empleadoService.agregarNuevoEmpleado(request.getEmpleado());
            empleadoService.agregarNuevoEmpleado(request.getEmpleado());
            // if (resultEmpleado.getIdNumeroEmpleado() != null) {
            // response.setEmpleado(resultEmpleado);
            // }

            return request;
        } catch (Exception e) {
            log.error("Ocurrio un error en metodo guardarFiliacionEmpleado: " + e.getMessage());
            throw new IllegalArgumentException("Ocurrio un error en metodo guardarFiliacionEmpleado: ");
        }

    }

    public FiliacionEntity guardarFiliacion(final FiliacionEntity request) throws Exception {
        try {
            if (request == null) {
                throw new IllegalArgumentException("El request no puede ser null.");
            }

            FiliacionEntity filiacion = filiacionRepository.findById(
                    request.getId() != null ? Math.toIntExact(request.getId()) : 0)
                    .orElse(new FiliacionEntity());

            actualizarDatosFiliaicon(filiacion, request);

            return filiacionRepository.saveAndFlush(filiacion);

        } catch (Exception e) {
            log.error("Error al guardar o actualizar la filiacion: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error unesperado al guardar o actualizar la filiacion", e);
        }
    }

    public ResponseEntity<?> obtenerFiliacionPorId(final Integer idFiliacion) {
        if (idFiliacion == null) {
            throw new IllegalArgumentException("El ID del centro de trabajo no puede ser null");
        }

        try {
            Optional<FiliacionEntity> resultF = filiacionRepository.findById(idFiliacion);

            return ResponseEntity.ok(resultF.get());

        } catch (Exception e) {
            log.error("Ocurrio un error inesperado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado");

        }
    }

    public void actualizarDatosFiliaicon(FiliacionEntity filiacion, FiliacionEntity request) {
        filiacion.setEstadoNom(request.getEstadoNom());
        filiacion.setNomMunicipio(request.getNomMunicipio());
        filiacion.setNomLocalidad(request.getNomLocalidad());
        filiacion.setNombrePadre(request.getNombrePadre());
        filiacion.setNombreMadre(request.getNombreMadre());
        filiacion.setActaNum(request.getActaNum());
        filiacion.setActaAnio(request.getActaAnio());
        filiacion.setActaFoja(request.getActaFoja());
        filiacion.setActaLlibro(request.getActaLlibro());
        filiacion.setCartillaNum(request.getCartillaNum());
        filiacion.setCartillaClase(request.getCartillaClase());
        filiacion.setNombreConyuge(request.getNombreConyuge());
        filiacion.setDoctoMigratorio(request.getDoctoMigratorio());
        filiacion.setFecha(request.getFecha());
        filiacion.setLugar(request.getLugar());
        filiacion.setReferPari1(request.getReferPari1());
        filiacion.setDomiPari1(request.getDomiPari1());
        filiacion.setLugarPari1(request.getLugarPari1());
        filiacion.setTelPari1(request.getTelPari1());
        filiacion.setReferPari2(request.getReferPari2());
        filiacion.setDomiPari2(request.getDomiPari2());
        filiacion.setLugarPari2(request.getLugarPari2());
        filiacion.setTelPari2(request.getTelPari2());
        filiacion.setReferAmi1(request.getReferAmi1());
        filiacion.setDomAmi1(request.getDomAmi1());
        filiacion.setLugarAmi1(request.getLugarAmi1());
        filiacion.setTelAmi1(request.getTelAmi1());
        filiacion.setReferAmi2(request.getReferAmi2());
        filiacion.setDomAmi2(request.getDomAmi2());
        filiacion.setLugarAmi2(request.getLugarAmi2());
        filiacion.setTelAmi2(request.getTelAmi2());
        filiacion.setColor(request.getColor());
        filiacion.setPelo(request.getPelo());
        filiacion.setFrente(request.getFrente());
        filiacion.setCejas(request.getCejas());
        filiacion.setOjos(request.getOjos());
        filiacion.setNariz(request.getNariz());
        filiacion.setBoca(request.getBoca());
        filiacion.setEstatura(request.getEstatura());
        filiacion.setSePartVisible(request.getSePartVisible());
        filiacion.setDocumento(request.getDocumento());
        filiacion.setCedula(request.getCedula());
        filiacion.setNomEstadoDom(request.getNomEstadoDom());
        filiacion.setNomMunicipioDom(request.getNomMunicipioDom());
        filiacion.setNomLocalidadDom(request.getNomLocalidadDom());
        filiacion.setFechaExpedicion(request.getFechaExpedicion());
        filiacion.setLugarNacimiento(request.getLugarNacimiento());
        filiacion.setNumeroExterior(request.getNumeroExterior());
        filiacion.setNumeroInterior(request.getNumeroInterior());
        filiacion.setCp(request.getCp());
        filiacion.setLugarDomicilio(request.getLugarDomicilio());
        filiacion.setPoblacion(request.getPoblacion());
        filiacion.setRfc(request.getRfc());
        filiacion.setTipoPersona(request.getTipoPersona());
        filiacion.setTelefono(request.getTelefono());
        filiacion.setCorreoElectronico(request.getCorreoElectronico());
        filiacion.setNombre(request.getNombre());
        filiacion.setApellidoPaterno(request.getApellidoPaterno());
        filiacion.setApellidoMaterno(request.getApellidoMaterno());
        filiacion.setNumeroDocumentoMigratorio(request.getNumeroDocumentoMigratorio());
        filiacion.setNumeroExpediente(request.getNumeroExpediente());
        filiacion.setCalidadMigratoria(request.getCalidadMigratoria());
        filiacion.setPlazoAmparaPermanenciaPais(request.getPlazoAmparaPermanenciaPais());
        filiacion.setAnoActaNacimiento(request.getAnoActaNacimiento());
        filiacion.setFormaPago(request.getFormaPago());
        filiacion.setNumeroCuenta(request.getNumeroCuenta());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerTEFiliacionPorRFC(final String rfc) {
        try {
            // Buscar la filiación por RFC
            Optional<TEFiliacionEntity> filiacionOpt = teFiliacionRepository.findByRfc(rfc);
            if (filiacionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No tiene filiación registrada");
            }

            TEFiliacionEntity filiacion = filiacionOpt.get();

            // Obtener documento PDF (te_docs)
            Optional<DocsFiliacionEntity> docOpt = docsFiliacionRepository.findByRfc(rfc);
            String path = docOpt.map(doc -> doc.getRuta() + "/" + doc.getFiliacion()).orElse(null);
            String estatus = docOpt.map(DocsFiliacionEntity::getEstatus).orElse("Desconocido");

            // Obtener persona por RFC
            PersonaEntity persona = personaService.buscarPersonaEntityPorRFC(rfc);
            if (persona == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No se encontró persona asociada al RFC.");
            }

            // Obtener empleado por persona
            Optional<EmpleadoEntity> empleadoOpt = empleadoService.buscarPorIdPersona(persona.getIdPersona());
            if (empleadoOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No se encontró empleado asociado a la persona.");
            }

            EmpleadoEntity empleado = empleadoOpt.get();
            Integer idEmpleado = empleado.getIdNumeroEmpleado();

            // Obtener trámite de tipo 1 (TR)
            List<Optional<TramiteEmpleadoEntity>> listTramiteOpt = tramiteEmpleadoRepository
                    .findByEmpleadoAndTipoTramite(idEmpleado, 1); // tipo 1 = TR

            Optional<TramiteEmpleadoEntity> tramiteOpt;

            Integer tramiteId = null;
            String folioTramite = null;

            if(!listTramiteOpt.isEmpty()) {
                tramiteOpt = listTramiteOpt.get(listTramiteOpt.size() - 1);
                if (tramiteOpt.isPresent()) {
                    TramiteEmpleadoEntity tramite = tramiteOpt.get();
                    tramiteId = tramite.getId();
                    folioTramite = tramite.getFolio();
                }
            }

            // Construir respuesta
            RespuestaFiliacionDTO response = new RespuestaFiliacionDTO();
            response.setFiliacion(filiacion);
            response.setPathDocumento(path);
            response.setEstatus(estatus);
            response.setTramiteId(tramiteId);
            response.setFolioTramite(folioTramite);
            response.setIdEmpleado(idEmpleado);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error al obtener TEFiliacion por RFC: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener TEFiliacion por RFC");
        }
    }

    /**
     * Método para actualizar una filiación existente por RFC.
     * 
     * @param request entidad con nuevos datos
     * @return ResponseEntity con mensaje de éxito o error
     */
    @Transactional
    public ResponseEntity<?> putFiliacionPorRFC(TEFiliacionEntity request) {
        try {
            // 1) Validar campos obligatorios
            validarCamposObligatoriosTEFiliacion(request);

            // 2) Recuperar la filiación existente por RFC
            TEFiliacionEntity filiacionExistente = teFiliacionRepository
                    .findByRfc(request.getRfc())
                    .orElse(null);
            if (filiacionExistente == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No existe una filiación registrada con el RFC: " + request.getRfc()));
            }

            // 3) Actualizar todos los campos de la entidad TEFiliacion
            filiacionExistente.setTelefono(request.getTelefono());
            filiacionExistente.setEmail(request.getEmail());
            filiacionExistente.setNombre(request.getNombre());
            filiacionExistente.setPrimerApellido(request.getPrimerApellido());
            filiacionExistente.setSegundoApellido(request.getSegundoApellido());
            filiacionExistente.setCalle(request.getCalle());
            filiacionExistente.setNumeroExterior(request.getNumeroExterior());
            filiacionExistente.setNumeroInterior(request.getNumeroInterior());
            filiacionExistente.setColonia(request.getColonia());
            filiacionExistente.setCodigoPostal(request.getCodigoPostal());
            filiacionExistente.setPoblacion(request.getPoblacion());
            filiacionExistente.setMunicipio(request.getMunicipio());
            filiacionExistente.setEntidadFederativa(request.getEntidadFederativa());
            filiacionExistente.setFechaNacimiento(request.getFechaNacimiento());
            filiacionExistente.setLugarNacimiento(request.getLugarNacimiento());
            filiacionExistente.setPoblacionNacimiento(request.getPoblacionNacimiento());
            filiacionExistente.setMunicipioNacimiento(request.getMunicipioNacimiento());
            filiacionExistente.setEstadoNacimiento(request.getEstadoNacimiento());
            filiacionExistente.setEstadoCivil(request.getEstadoCivil());
            filiacionExistente.setNombreConyuge(request.getNombreConyuge());
            filiacionExistente.setNombrePadre(request.getNombrePadre());
            filiacionExistente.setNombreMadre(request.getNombreMadre());
            filiacionExistente.setActaNumero(request.getActaNumero());
            filiacionExistente.setAnoRegistro(request.getAnoRegistro());
            filiacionExistente.setFoja(request.getFoja());
            filiacionExistente.setLibro(request.getLibro());
            filiacionExistente.setNumeroCartilla(request.getNumeroCartilla());
            filiacionExistente.setNombreConocido1(request.getNombreConocido1());
            filiacionExistente.setDomicilioConocido1(request.getDomicilioConocido1());
            filiacionExistente.setLugarConocido1(request.getLugarConocido1());
            filiacionExistente.setTelefonoConocido1(request.getTelefonoConocido1());
            filiacionExistente.setNombreConocido2(request.getNombreConocido2());
            filiacionExistente.setDomicilioConocido2(request.getDomicilioConocido2());
            filiacionExistente.setLugarConocido2(request.getLugarConocido2());
            filiacionExistente.setTelefonoConocido2(request.getTelefonoConocido2());
            filiacionExistente.setNombreFamiliar1(request.getNombreFamiliar1());
            filiacionExistente.setDomicilioFamiliar1(request.getDomicilioFamiliar1());
            filiacionExistente.setLugarFamiliar1(request.getLugarFamiliar1());
            filiacionExistente.setTelefonoFamiliar1(request.getTelefonoFamiliar1());
            filiacionExistente.setNombreFamiliar2(request.getNombreFamiliar2());
            filiacionExistente.setDomicilioFamiliar2(request.getDomicilioFamiliar2());
            filiacionExistente.setLugarFamiliar2(request.getLugarFamiliar2());
            filiacionExistente.setTelefonoFamiliar2(request.getTelefonoFamiliar2());
            filiacionExistente.setPigmentacion(request.getPigmentacion());
            filiacionExistente.setPelo(request.getPelo());
            filiacionExistente.setFrente(request.getFrente());
            filiacionExistente.setCejas(request.getCejas());
            filiacionExistente.setOjos(request.getOjos());
            filiacionExistente.setNariz(request.getNariz());
            filiacionExistente.setBoca(request.getBoca());
            filiacionExistente.setSenasVisibles(request.getSenasVisibles());
            filiacionExistente.setEstatura(request.getEstatura());
            filiacionExistente.setMetodoPago(request.getMetodoPago());
            filiacionExistente.setCuentaClabe(request.getCuentaClabe());
            filiacionExistente.setFechaInicio(request.getFechaInicio());
            filiacionExistente.setFechaFin(request.getFechaFin());
            filiacionExistente.setCurp(request.getCurp());
            filiacionExistente.setNumeroExpediente(request.getNumeroExpediente());
            filiacionExistente.setCalidadMigratoria(request.getCalidadMigratoria());
            filiacionExistente.setEstatusCartilla(request.getEstatusCartilla());
            filiacionExistente.setPadreFinado(request.getPadreFinado());
            filiacionExistente.setMadreFinado(request.getMadreFinado());
            filiacionExistente.setNumeroDocumentoMigratorio(request.getNumeroDocumentoMigratorio());
            filiacionExistente.setNumeroRegistro(request.getNumeroRegistro());
            filiacionExistente.setFechaRegistro(request.getFechaRegistro());
            filiacionExistente.setGeneroId(request.getGeneroId());
            TEFiliacionEntity filiacionActualizada = teFiliacionRepository.saveAndFlush(filiacionExistente);

            // 4) Actualizar Persona
            PersonaEntity persona = personaService.buscarPersonaEntityPorRFC(request.getRfc());
            if (persona == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No se encontró persona para el RFC: " + request.getRfc()));
            }
            persona.setNombre(request.getNombre());
            persona.setPrimerApellido(request.getPrimerApellido());
            persona.setSegundoApellido(request.getSegundoApellido());
            persona.setRfc(request.getRfc());
            personaRepository.save(persona);

            // 5) Actualizar Empleado
            EmpleadoEntity empleado = empleadoService
                    .buscarPorIdPersona(persona.getIdPersona())
                    .orElse(null);
            if (empleado == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No se encontró empleado para la persona."));
            }
            empleado.setTelefono(request.getTelefono());
            empleado.setEmail(request.getEmail());
            empleado.setNivelMaximoDeEstudiosId(request.getNivelMaximoDeEstudiosId());
            empleado.setCedula(request.getCedula());
            empleado.setFolioCredencial(request.getFolioCredencial());
            empleado.setGeneroId(request.getGeneroId());
            empleado.setEstadoCivilId(request.getEstadoCivilId());
            empleadoService.actualizarEmpleadoExistente(empleado);

            // 6) Recuperar trámite de FILIACIÓN existente
            TramiteEmpleadoEntity tramite = tramiteEmpleadoRepository
                    .findFiliacionTramiteByEmpleado(empleado.getIdNumeroEmpleado())
                    .orElse(null);
            if (tramite == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No existe trámite de filiación para el empleado " + empleado.getIdNumeroEmpleado()));
            }

            // 7) Obtener el documento existente para extraer el folio FI
            DocumentosEmpleadoEntity docExistente = documentosEmpleadoRepository
                    .findFirstByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoId(
                            empleado.getIdNumeroEmpleado(),
                            tramite.getId(),
                            TipoDocumento.FILIACION.getId()
                    )
                    .orElse(null);
            if (docExistente == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No existe documento de filiación para actualizar."));
            }
            String nombreActual = Paths.get(docExistente.getRutaDocumento()).getFileName().toString();
            String folioFI = nombreActual.substring(0, nombreActual.indexOf('_'));

            // 8) Generar PDF temporal y mover al directorio definitivo
            String rutaTemp = generarPdfFiliacion(filiacionActualizada, folioFI);
            Path carpeta = Paths.get(BASE_STORAGE_PATH, "registro_empleado_" + empleado.getIdNumeroEmpleado());
            Files.createDirectories(carpeta);
            String nuevoNombre = folioFI + "_" + request.getRfc() + "__FILIACION.pdf";
            Path destino = carpeta.resolve(nuevoNombre);
            Files.move(Path.of(rutaTemp), destino, StandardCopyOption.REPLACE_EXISTING);

            // 9) Actualizar parámetros del documento en la BD
            docExistente.setRutaDocumento(destino.toString());
            docExistente.setFechaCarga(new java.sql.Date(System.currentTimeMillis()));
            docExistente.setValidado(false);
            docExistente.setUsuarioId(null);
            docExistente.setFechaValidacion(null);
            documentosEmpleadoRepository.save(docExistente);

            // 10) Construir y devolver la respuesta
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("filiacion",     filiacionActualizada);
            resp.put("pathDocumento", destino.toString());
            resp.put("estatus",       "Sin Firmar");
            resp.put("tramiteId",     tramite.getId());
            resp.put("folioTramite",  folioFI);
            resp.put("idEmpleado",    empleado.getIdNumeroEmpleado());
            return ResponseEntity.ok(resp);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error al actualizar filiación para RFC {}: {}", request.getRfc(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al actualizar filiación: " + e.getMessage()));
        }
    }


    /**
     * Metodo para guardar filiacion por rfc
     * 
     * @param request
     * @return
     * @throws Exception
     */
    @Transactional
    public ResponseEntity<?> guardarTEFiliacionPorRFC(TEFiliacionEntity request) {
        try {
            // 1) Validar campos obligatorios
            validarCamposObligatoriosTEFiliacion(request);

            // 2) Verificar unicidad de RFC y CURP
            if (!teFiliacionRepository.findAllByRfc(request.getRfc()).isEmpty()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Ya existe una filiación registrada con el RFC: " + request.getRfc()));
            }
            if (teFiliacionRepository.findByCurp(request.getCurp()).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Ya existe una filiación registrada con el CURP: " + request.getCurp()));
            }

            // 3) Ajustar tipo de trámite y guardar TEFiliación
            request.setTipoTramiteId(Integer.parseInt(TipoTramite.TRAMITE.getId()));
            TEFiliacionEntity guardado = teFiliacionRepository.saveAndFlush(request);

            // 4) Crear persona y empleado
            PersonaEntity persona = guardarNuevaPesona(guardado);
            EmpleadoEntity nuevoEmpleado = guardarNuevoEmpleado(guardado, persona);

            // 5) Generar folio FI y PDF temporal
            String folioFI = folioService.generarFolio(TipoFolio.FILIACION.getId());
            String rutaTempPdf = generarPdfFiliacion(guardado, folioFI);

            // 6) Crear nuevo trámite con folio
            TramiteEmpleadoEntity tramite = guardarNuevoTramiteEmpleado(guardado, nuevoEmpleado);

            // 7) Crear carpeta específica del empleado
            Path carpeta = Paths.get(BASE_STORAGE_PATH,
                    "documentos_filiacion",
                    "registro_empleado_" + nuevoEmpleado.getIdNumeroEmpleado());
            Files.createDirectories(carpeta);

            // 8) Mover y renombrar el PDF al formato "{folio}_{rfc}__FILIACION.pdf"
            String nombreFinal = folioFI + "_" + request.getRfc() + "__FILIACION.pdf";
            Path destino = carpeta.resolve(nombreFinal);
            Files.move(Path.of(rutaTempPdf), destino, StandardCopyOption.REPLACE_EXISTING);

            // 9) Registrar en documentos_empleado
            DocumentosEmpleadoEntity doc = new DocumentosEmpleadoEntity();
            doc.setIdRegistroEmpleado(nuevoEmpleado.getIdNumeroEmpleado());
            doc.setIdTramiteEmpleado(tramite.getId());
            doc.setTipoDocumentoId(TipoDocumento.FILIACION.getId());
            doc.setRutaDocumento(destino.toString());
            doc.setFechaCarga(new java.sql.Date(System.currentTimeMillis()));
            doc.setValidado(false);
            doc.setUsuarioId(null);
            doc.setFechaValidacion(null);
            documentosEmpleadoRepository.save(doc);

            // 10) Construir respuesta
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("filiacion",        guardado);
            response.put("pathDocumento",    destino.toString());
            response.put("estatus",          "Sin Firmar");
            response.put("tramiteId",        tramite.getId());
            response.put("folioTramite",     folioFI);
            response.put("idEmpleado",       nuevoEmpleado.getIdNumeroEmpleado());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error al guardar filiación para RFC {}: {}", request.getRfc(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al guardar filiación: " + e.getMessage()));
        }
    }

    public String leerArchivoFiliacion() {
        Resource resource = resourceLoader.getResource("classpath:reportes/Filiacion03.html");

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

    public String generarPdfFiliacion(TEFiliacionEntity datos, String folioFI) throws Exception {

        // 1. Cargar HTML desde resources

        // Resource htmlTemplate =
        // resourceLoader.getResource("classpath:reportes/Filiacion03.html");
        // String cuerpo = FileUtils.readFileToString(htmlTemplate.getFile(),
        // StandardCharsets.UTF_8);

        ParametrosSistemaEntity personaAutoriza = null;
        ParametrosSistemaEntity puestoAutoriza = null;
        try {

            personaAutoriza = parametrossistemaservice.obtenerParametroSistemaPorId(ParametrosSistema.PERSONA_AUTORIZA_FILIACION.getId());
            puestoAutoriza = parametrossistemaservice.obtenerParametroSistemaPorId(ParametrosSistema.PUESTO_AUTORIZA_FILIACION.getId());

        }catch(Exception e){

        }

        Locale localeMX = new Locale("es_MX");

        String pattern = "dd/MM/yyyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);

        String cuerpo = leerArchivoFiliacion();

        // 2. Reemplazar datos en el HTML
        cuerpo = cuerpo.replaceAll("#CURP#", datos.getCurp());
        cuerpo = cuerpo.replaceAll("#RFC#", datos.getRfc());
        cuerpo = cuerpo.replaceAll("#NOREGISTRO#", datos.getNumeroRegistro());

        // Generar el folio tipo FI y colocarlo en la plantilla
        cuerpo = cuerpo.replaceAll("#NOFOLIO#", folioFI);

        cuerpo = cuerpo.replaceAll("#CLAVECOBRO#", "N/A");
        cuerpo = cuerpo.replaceAll("#NOMBRE#",
                (datos.getNombre() + " " + datos.getPrimerApellido() + " " + datos.getSegundoApellido()).toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#TELEFONO#", Optional.ofNullable(datos.getTelefono()).orElse(""));
        cuerpo = cuerpo.replaceAll("#DOMICILIO#", datos.getCalle().toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#COLONIA#", datos.getColonia().toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#EXTERIOR#", datos.getNumeroExterior());
        cuerpo = cuerpo.replaceAll("#INTERIOR#", datos.getNumeroInterior());
        cuerpo = cuerpo.replaceAll("#CP#", datos.getCodigoPostal());
        cuerpo = cuerpo.replaceAll("#LUGAR#", datos.getMunicipio().toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#POBLACIONDOMICILIO#", datos.getPoblacion().toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#ENTIDADDOMICILIO#", getNombreEstado(datos.getEntidadFederativa()).toUpperCase(localeMX));;
        cuerpo = cuerpo.replaceAll("#LUGARDENACIMIENTO#", datos.getLugarNacimiento().toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#POBLACION#", datos.getPoblacionNacimiento().toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#MUNICIPIO#", getNombreMunicipio(datos.getEstadoNacimiento(),datos.getMunicipioNacimiento()).toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#ESTADO#", getNombreEstado(datos.getEstadoNacimiento()).toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#FECHANACIMIENTO#", simpleDateFormat.format(datos.getFechaNacimiento()));
        cuerpo = cuerpo.replaceAll("#ESTADOCIVIL#", getEstadoCivil(datos.getEstadoCivil()).toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#NOMBRECONYUGE#", datos.getNombreConyuge().toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#NOMBREPADRE#", datos.getNombrePadre().toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#NOMBREMADRE#", datos.getNombreMadre().toUpperCase(localeMX));
        cuerpo = cuerpo.replaceAll("#ACTANUMERO#", String.valueOf(datos.getActaNumero()));
        cuerpo = cuerpo.replaceAll("#ANIO#", String.valueOf(datos.getAnoRegistro()));
        cuerpo = cuerpo.replaceAll("#FOJA#", String.valueOf(datos.getFoja()));
        cuerpo = cuerpo.replaceAll("#LIBRO#", String.valueOf(datos.getLibro()));
        cuerpo = cuerpo.replaceAll("#CARTILLASNM#", datos.getNumeroCartilla());
        cuerpo = cuerpo.replaceAll("#LUGARREGISTRO#", "N/A");
        cuerpo = cuerpo.replaceAll("#FECHAREGISTRO#", simpleDateFormat.format(datos.getFechaRegistro()));
        cuerpo = cuerpo.replaceAll("#NOMBRECONOCIDO1#", datos.getNombreConocido1());
        cuerpo = cuerpo.replaceAll("#DOMICILIONOCIDO1#", datos.getDomicilioConocido1());
        cuerpo = cuerpo.replaceAll("#LUGARCONOCIDO1#", datos.getLugarConocido1());
        cuerpo = cuerpo.replaceAll("#NOMBRECONOCIDO2#", datos.getNombreConocido2());
        cuerpo = cuerpo.replaceAll("#DOMICILIONOCIDO2#", datos.getDomicilioConocido2());
        cuerpo = cuerpo.replaceAll("#LUGARCONOCIDO2#", datos.getLugarConocido2());
        cuerpo = cuerpo.replaceAll("#NOMBREPARIENTE1#", datos.getNombreFamiliar1());
        cuerpo = cuerpo.replaceAll("#DOMICILIOPARIENTE1#", datos.getDomicilioFamiliar1());
        cuerpo = cuerpo.replaceAll("#LUGARPARIENTE1#", datos.getLugarFamiliar1());
        cuerpo = cuerpo.replaceAll("#NOMBREPARIENTE2#", datos.getNombreFamiliar2());
        cuerpo = cuerpo.replaceAll("#DOMICILIOPARIENTE2#", datos.getDomicilioFamiliar2());
        cuerpo = cuerpo.replaceAll("#LUGARPARIENTE2#", datos.getLugarFamiliar2());
        cuerpo = cuerpo.replaceAll("#PIGMENTACION#", datos.getPigmentacion());
        cuerpo = cuerpo.replaceAll("#PELO#", datos.getPelo());
        cuerpo = cuerpo.replaceAll("#CEJAS#", datos.getCejas());
        cuerpo = cuerpo.replaceAll("#FRENTE#", datos.getFrente());
        cuerpo = cuerpo.replaceAll("#OJOS#", datos.getOjos());
        cuerpo = cuerpo.replaceAll("#BOCA#", datos.getBoca());
        cuerpo = cuerpo.replaceAll("#NARIZ#", datos.getNariz());
        cuerpo = cuerpo.replaceAll("#ESTATURA#", datos.getEstatura() + " mts.");
        cuerpo = cuerpo.replaceAll("#SENASVISIBLES#", datos.getSenasVisibles());
        cuerpo = cuerpo.replaceAll("#USUARIOREGISTRADO#", datos.getUsuarioResponsableFiliacion().toUpperCase());
        cuerpo = cuerpo.replaceAll("#PERSONA_AUTORIZA#", (personaAutoriza.getValor_parametro()).toUpperCase());
        cuerpo = cuerpo.replaceAll("#PUESTO_AUTORIZA#", (puestoAutoriza.getValor_parametro()).toUpperCase());

        // 3. Crear carpeta si no existe
        String carpetaDestino = BASE_STORAGE_PATH;
        File carpeta = new File(carpetaDestino);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        // 4. Crear nombre y ruta del archivo
        String nombreArchivo = datos.getRfc() + "_FILIACION.pdf";
        String rutaFinal = Paths.get(carpetaDestino, nombreArchivo).toString();

        // 5. Convertir HTML a PDF
        HtmlToPdfConverter converter = new HtmlToPdfConverter();
        converter.converter(cuerpo, rutaFinal);

        return rutaFinal;
    }

    public ResponseEntity<?> getPlantillaFiliacionByRFC(String rfc) {
        try {
            // Buscar el documento en la base de datos
            Optional<DocsFiliacionEntity> docOpt = docsFiliacionRepository.findByRfc(rfc);

            if (!docOpt.isPresent() || docOpt.get().getFiliacion() == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No se encontró la plantilla para el RFC: " + rfc);
            }

            // Obtener el nombre del archivo
            String filename = docOpt.get().getFiliacion();
            Path filePath = Paths.get(BASE_STORAGE_PATH, filename);

            // Verificar si el archivo existe
            if (!Files.exists(filePath)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("El archivo no se encontró en el sistema.");
            }

            // Cargar el archivo como recurso
            Resource fileResource = new UrlResource(filePath.toUri());

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(fileResource);

        } catch (Exception e) {
            log.error("Error al obtener la plantilla de filiación para RFC {}: {}", rfc, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener la plantilla de filiación.");
        }
    }

    private void validarCamposObligatoriosTEFiliacion(TEFiliacionEntity request) {
        // Helper para revisar longitud
        BiConsumer<String, Integer> validarLongitud = (valor, max) -> {
            if (valor != null && valor.length() > max)
                throw new IllegalArgumentException(
                        "El valor '" + valor + "' excede la longitud máxima de " + max + " caracteres.");
        };

        // Apellidos y nombre
        if (isBlank(request.getPrimerApellido()))
            throw new IllegalArgumentException("El primer apellido es obligatorio.");
        validarLongitud.accept(request.getPrimerApellido(), 50);

        if (isBlank(request.getSegundoApellido()))
            throw new IllegalArgumentException("El segundo apellido es obligatorio.");
        validarLongitud.accept(request.getSegundoApellido(), 50);

        if (isBlank(request.getNombre()))
            throw new IllegalArgumentException("El nombre es obligatorio.");
        validarLongitud.accept(request.getNombre(), 100);

        // CURP y RFC
        if (isBlank(request.getCurp()) || !request.getCurp().matches("^[A-Z]{4}\\d{6}[HM][A-Z]{5}[0-9A-Z]\\d$"))
            throw new IllegalArgumentException("La CURP es inválida.");
        validarLongitud.accept(request.getCurp(), 18);

        if (isBlank(request.getRfc()) || !request.getRfc().matches("^[A-ZÑ&]{4}\\d{6}[A-Z0-9]{3}$"))
            throw new IllegalArgumentException("El RFC es inválido.");
        validarLongitud.accept(request.getRfc(), 13);

        // Dirección
        if (isBlank(request.getCalle()))
            throw new IllegalArgumentException("La calle es obligatoria.");
        validarLongitud.accept(request.getCalle(), 100);

        if (isBlank(request.getNumeroExterior()))
            throw new IllegalArgumentException("El número exterior es obligatorio.");
        validarLongitud.accept(request.getNumeroExterior(), 10);

        validarLongitud.accept(request.getNumeroInterior(), 10);

        if (isBlank(request.getColonia()))
            throw new IllegalArgumentException("La colonia es obligatoria.");
        validarLongitud.accept(request.getColonia(), 100);

        if (isBlank(request.getPoblacion()))
            throw new IllegalArgumentException("La población es obligatoria.");
        validarLongitud.accept(request.getPoblacion(), 100);

        if (isBlank(request.getMunicipio()))
            throw new IllegalArgumentException("El municipio es obligatorio.");
        validarLongitud.accept(request.getMunicipio(), 100);

        if (isBlank(request.getCodigoPostal()) || !request.getCodigoPostal().matches("^\\d{5}$"))
            throw new IllegalArgumentException("El código postal debe tener 5 dígitos.");
        validarLongitud.accept(request.getCodigoPostal(), 5);

        if (isBlank(request.getEntidadFederativa()))
            throw new IllegalArgumentException("La entidad federativa es obligatoria.");
        validarLongitud.accept(request.getEntidadFederativa(), 100);

        // Nacimiento
        if (request.getFechaNacimiento() == null)
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");

        if (isBlank(request.getLugarNacimiento()))
            throw new IllegalArgumentException("El lugar de nacimiento es obligatorio.");
        validarLongitud.accept(request.getLugarNacimiento(), 100);

        if (isBlank(request.getPoblacionNacimiento()))
            throw new IllegalArgumentException("La población de nacimiento es obligatoria.");
        validarLongitud.accept(request.getPoblacionNacimiento(), 100);

        if (isBlank(request.getMunicipioNacimiento()))
            throw new IllegalArgumentException("El municipio de nacimiento es obligatorio.");
        validarLongitud.accept(request.getMunicipioNacimiento(), 100);

        if (isBlank(request.getEstadoNacimiento()))
            throw new IllegalArgumentException("El estado de nacimiento es obligatorio.");
        validarLongitud.accept(request.getEstadoNacimiento(), 100);

        // Acta
        if (request.getActaNumero() == null || request.getActaNumero() < 0)
            throw new IllegalArgumentException("El número de acta debe ser mayor o igual a 0.");

        if (request.getFoja() == null)
            throw new IllegalArgumentException("La foja es obligatoria.");
        if (request.getLibro() == null)
            throw new IllegalArgumentException("El libro es obligatorio.");

        // Padres
        validarLongitud.accept(request.getNombrePadre(), 100);
        validarLongitud.accept(request.getNombreMadre(), 100);

        // Migración
        validarLongitud.accept(request.getNumeroCartilla(), 20);
        validarLongitud.accept(request.getEstatusCartilla(), 20);
        validarLongitud.accept(request.getNumeroDocumentoMigratorio(), 50);
        validarLongitud.accept(request.getNumeroExpediente(), 50);
        validarLongitud.accept(request.getCalidadMigratoria(), 30);

        // Ciudad y estado
        if (isBlank(request.getCiudad()))
            throw new IllegalArgumentException("La ciudad es obligatoria.");
        validarLongitud.accept(request.getCiudad(), 100);

        if (isBlank(request.getEstado()))
            throw new IllegalArgumentException("El estado es obligatorio.");
        validarLongitud.accept(request.getEstado(), 100);

        if (request.getFechaRegistro() == null)
            throw new IllegalArgumentException("La fecha de registro es obligatoria.");

        // Características físicas
        if (request.getEstatura() == null || request.getEstatura() <= 0)
            throw new IllegalArgumentException("La estatura debe ser mayor a 0.");

        validarLongitud.accept(request.getPigmentacion(), 30);
        validarLongitud.accept(request.getPelo(), 30);
        validarLongitud.accept(request.getFrente(), 20);
        validarLongitud.accept(request.getCejas(), 20);
        validarLongitud.accept(request.getOjos(), 30);
        validarLongitud.accept(request.getNariz(), 20);
        validarLongitud.accept(request.getBoca(), 20);

        // Referencias personales y familiares
        validarLongitud.accept(request.getNombreConocido1(), 100);
        validarLongitud.accept(request.getDomicilioConocido1(), 1000); // text
        validarLongitud.accept(request.getLugarConocido1(), 150);
        validarLongitud.accept(request.getNombreConocido2(), 100);
        validarLongitud.accept(request.getDomicilioConocido2(), 1000);
        validarLongitud.accept(request.getLugarConocido2(), 150);
        validarLongitud.accept(request.getNombreFamiliar1(), 100);
        validarLongitud.accept(request.getDomicilioFamiliar1(), 1000);
        validarLongitud.accept(request.getLugarFamiliar1(), 150);
        validarLongitud.accept(request.getNombreFamiliar2(), 100);
        validarLongitud.accept(request.getDomicilioFamiliar2(), 1000);
        validarLongitud.accept(request.getLugarFamiliar2(), 150);

        // CLABE y método de pago
        if (isBlank(request.getCuentaClabe()) || !request.getCuentaClabe().matches("^\\d{18}$"))
            throw new IllegalArgumentException("La CLABE debe contener 18 dígitos numéricos.");
        validarLongitud.accept(request.getCuentaClabe(), 18);

        if (isBlank(request.getMetodoPago()))
            throw new IllegalArgumentException("El método de pago es obligatorio.");
        validarLongitud.accept(request.getMetodoPago(), 20);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public PersonaEntity guardarNuevaPesona(TEFiliacionEntity request) throws Exception {
        PersonaEntity newPersona = new PersonaEntity();

        newPersona.setNombre(request.getNombre());
        newPersona.setPrimerApellido(request.getPrimerApellido());
        newPersona.setSegundoApellido(request.getSegundoApellido());
        newPersona.setRfc(request.getRfc());
        newPersona.setTipoPersona(TipoPersona.FISICA);
        System.out.println(newPersona);

        return personaService.guardarPersona(newPersona);
    }

    public EmpleadoEntity guardarNuevoEmpleado(TEFiliacionEntity request, PersonaEntity persona) throws Exception {
        EmpleadoEntity newEmpleado = new EmpleadoEntity();

        newEmpleado.setCedula(request.getCedula());
        newEmpleado.setAnioEgreso(request.getAnioEgreso());
        newEmpleado.setNivelMaximoDeEstudiosId(request.getNivelMaximoDeEstudiosId());
        newEmpleado.setEscuelaEgreso(request.getEscuelaEgreso());
        newEmpleado.setArea(request.getArea());
        newEmpleado.setActInact(request.getActInact());
        newEmpleado.setEmail(request.getEmail());
        newEmpleado.setTelefono(request.getTelefono());
        newEmpleado.setCURP(request.getCurp());
        newEmpleado.setNSS(request.getNss());

        // relaciones
        newEmpleado.setGeneroId(request.getGeneroId());
        newEmpleado.setEstadoCivilId(request.getEstadoCivilId());

        // usa ID real de persona
        newEmpleado.setPersona(persona);

        // usa ID real de filiacion (de la entidad guardada)
        newEmpleado.setFiliacionId(request.getId()); // <- opcional si ya tienes el guardado

        newEmpleado.setFolioCredencial(request.getFolioCredencial());

        newEmpleado.setNumeroEmpleado( folioService.generarFolio("8") );

        return empleadoService.agregarNuevoEmpleado(newEmpleado);
    }

    public TramiteEmpleadoEntity guardarNuevoTramiteEmpleado(TEFiliacionEntity request, EmpleadoEntity empleado) throws Exception {

        TramiteRequest tramiteRequest = new TramiteRequest();

        tramiteRequest.setTipoTramiteId(request.getTipoTramiteId());
        tramiteRequest.setNumeroEmpleadoId(empleado.getIdNumeroEmpleado());
        tramiteRequest.setConOrden(true);
        tramiteRequest.setConVacante(true);

        return tramiteEmpleadoService.guardarTramite(tramiteRequest).getBody();
    }

    private String getNombreMunicipio(String estadoStr, String municipioStr){

        try{

            if( municipioStr == null )
                return "";

            Integer municipioId = Integer.parseInt(municipioStr);
            Integer estadoId = Integer.parseInt(estadoStr);

            TipoCatalogoMunicipiosEntity lstTown = tipoCatalogoMunicipiosRepository.getMunicipiosById(estadoId,municipioId).orElseThrow( () -> new IllegalArgumentException("Sin Resultados"));;

            return lstTown.getNombre();

        }catch( Exception e ){
            return municipioStr;
        }

    }

    private String getNombreEstado(String estadoStr){

        try{

            if( estadoStr == null )
                return "";

            Integer estadoId = Integer.parseInt(estadoStr);
            TipoCatalogoEstadosEntity estado = tipoCatalogoEstadosRepository.getEstadoById(estadoId).orElseThrow( () -> new IllegalArgumentException("Sin Resultados"));;

            return estado.getEstado();

        }catch( Exception e ){
            return estadoStr;
        }

    }

    private String getEstadoCivil(String edoCivil){

        try{

            if( edoCivil == null )
                return "";

            Integer estadoCivilId = Integer.parseInt(edoCivil);

            List<EstadoCivilEntity> lstEdoCivil = estadoCivilRepository.findAll();

            for( EstadoCivilEntity edoCivilItem : lstEdoCivil ){
                if((estadoCivilId+"").equals(edoCivilItem.getId())){
                    return edoCivilItem.getDescripcion();
                }
            }
            return "";

        }catch( Exception e ){
            return edoCivil;
        }

    }

    // @Transactional(readOnly = true)
    // public List<TEFiliacionEntity> getDatosPlantillaFiliacion(String rfc) {
    // try {
    // return teFiliacionRepository.findByRfc(rfc);
    // } catch (Exception e) {
    // log.error("Error al obtener datos de la plantilla de filiación por RFC {}:
    // {}", rfc, e.getMessage(), e);
    // throw new RuntimeException("Error inesperado al obtener los datos de la
    // plantilla de filiación", e);
    // }
    // }

}

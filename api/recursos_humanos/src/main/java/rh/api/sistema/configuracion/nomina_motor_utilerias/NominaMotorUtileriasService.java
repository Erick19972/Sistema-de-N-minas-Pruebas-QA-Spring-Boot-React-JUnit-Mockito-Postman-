package rh.api.sistema.configuracion.nomina_motor_utilerias;

import jakarta.persistence.EntityNotFoundException;
import org.apache.poi.ss.usermodel.*;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.convert.ImageConverter;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.FiltrosBusquedaRequest;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesConceptosDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorTotalesService;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCatPuestosDTO;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosPuestosResponse;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.*;
import rh.api.sistema.configuracion.nomina_motor_utilerias.utilities.TabuladorUtilities;
import rh.api.sistema.folios.FolioService;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.*;
import rh.core.utils.*;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.core.io.ResourceLoader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCatPuestosDTO;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosPuestosResponse;
import rh.api.sistema.folios.FolioService;

@Service
@Slf4j
public class NominaMotorUtileriasService {

    @Autowired
    private TEFiliacionRepository teFiliacionRepository;

    @Autowired
    private FiliacionRepository filiacionRepository;

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private TcTccRepository tcTccRepository;

    @Autowired
    private MotorNominaCentroTrabajoRepository notorNominaCentroTrabajoRepository;

    @Autowired
    private NominaMotorEmpleadoPlazaRepository nominaMotorEmpPlazaRepository;

    @Autowired
    private NominaMotorPlazaRepository nominaMotorPlazaRepository;

    @Autowired
    private NominaMotorCatPuestoRepository motorNCatPuestoRepository;

    @Autowired
    private MotorNominaCategoryRepository motorNomiCategoryRepo;

    @Autowired
    private MotorNominaClaveFederalRepository motorNomiClaveFederalRepo;

    @Autowired
    private NominaMotorCapitalHumanoRepository capitalHumanoRepo;

    @Autowired
    private MotorNominaClaveFederalRepository cveFedRepository;

    @Autowired
    private MotorNominaPuestoRepository puestoRepository;

    @Autowired
    private MotorNominaCategoryRepository categoryRepository;

    @Autowired
    private NominaMotorPerceptionRepository perceptionRepository;

    @Autowired
    private NominaMotorTabuladorConPlanRepository tabuladorRepository;

    @Autowired
    private TipoTabuladorRepository tipoTabuladorRepository;

    @Autowired
    private NominaMotorEmpleadoCapitalHumanoPlazasRepository emplCapitalHumRepo;

    @Autowired
    private RegimenIssteZacRepository regIssteZazRepo;

    @Autowired
    private ResourceLoader resourceLoader; // Inyección de ResourceLoader

    @Autowired
    private FolioService folioService;

    @Autowired
    private NominaMotorTipoTabuladorRepository nominaMotorTipoTabuladorRepository;

    @Value("${documentos.ruta-base}")
    private String BASE_STORAGE_PATH;

    @Autowired
    private UsuariosRegistradosRepository userRepository;

    @Autowired
    private NominaMotorTotalesService nominaMotorTotalesService;

    private BigDecimal totalLiguido;

    // @Autowired
    // private PasswordEncoder passwordEncoder;


    public ResponseEntity<?> generaPDFPreNomina(FiltrosBusquedaRequest filtros, Pageable pageable) {
        try {

            String rutaDestino = BASE_STORAGE_PATH;
            String cuerpo = leerArchivoPreNomina();

            String pattern = "dd/MM/yyyy HH:mm:ss";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
            String fechaHoy = simpleDateFormat.format(new Date());
 

            // Inserta la fecha del documento convertida a texto.
            //cuerpo = cuerpo.replace("#FECHA#", fechaHoy);

            Page<NominaMotorTotalesDTO> resultado = nominaMotorTotalesService.buscarPorFiltros(filtros, pageable);
 
            String body = generarHtmlBody(resultado, fechaHoy);
  
        /*    FileWriter writer;
        try {
                writer = new FileWriter("D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\body_Prenomina.txt");
                writer.write(body);
                writer.close();
            }catch(Exception es){
                    System.out.println(es);
            }
            */

            cuerpo = cuerpo.replace("#BODY_REPORTE#", body);


            String folioPreNomina = "QN" +System.currentTimeMillis() ;
            String nombreArchivo = folioPreNomina+ ".pdf";
            // String pathCompleto = rutaDestino + "/" + nombreArchivo;
            String pathCompleto = nombreArchivo;
            HtmlToPdfConverter converter = new HtmlToPdfConverter();
            converter.converter(cuerpo, pathCompleto);

            String rutaDocumento = rutaDestino + "/" + nombreArchivo;

            Path carpeta = Paths.get(BASE_STORAGE_PATH,
                    "documentos_temporales");

            Files.createDirectories(carpeta);

            Path destino = carpeta.resolve(nombreArchivo);
            Files.move(Path.of(pathCompleto), destino, StandardCopyOption.REPLACE_EXISTING);

            if (rutaDocumento == null || rutaDocumento.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("La ruta del documento no está disponible para el ID: " + folioPreNomina);
            }

            try {

                if (!Files.exists(destino)) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("El archivo no existe en la ruta: " + rutaDocumento);
                }

                byte[] pdfBytes = Files.readAllBytes(destino);

                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + destino.getFileName().toString() + "\"")
                        .body(pdfBytes);
            } catch (IOException e) {
                log.error("Error al leer el archivo: {}", e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error al leer el archivo.");
            }

            } catch (Exception e) {
                log.error("Error al generar PDF para PreNomina: {}", e.getMessage(), e);

                // Se retorna una respuesta HTTP 500 con el mensaje de error al cliente o
                // consumidor del servicio.
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error al generar PDF del PreNomina: " + e.getMessage());
            }

    }



    public Boolean poblarHbilitadoCCT() {

        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        List<CatEmpleadoBase> datosEmpleados = redfFile.getHbilitadoCctFile(null);

        for (CatEmpleadoBase tmpFil : datosEmpleados) {

            if (tmpFil.getCentroTrabajo() != null) {
                Optional<MotorNominaCentroTrabajoEntity> centro = notorNominaCentroTrabajoRepository
                        .findByClaveCct(tmpFil.getCentroTrabajo());

                if (centro.isPresent()) {

                    MotorNominaCentroTrabajoEntity centroDB = centro.get();
                    centroDB.setHabilitado(tmpFil.getNombreCct().replace(".0", ""));

                    notorNominaCentroTrabajoRepository.save(centroDB);
                    System.out.println("Update ...!! ");
                }
            }
        }

        return true;
    }

    public Boolean processFechasEmpleadoPlaza() {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        int u = 0;
        List<CatEmpleadoBase> datosEmpleados = redfFile.getEmpleadosFechas();

        for (CatEmpleadoBase tmpFil : datosEmpleados) {

        }

        FileWriter writer;
        try {
            writer = new FileWriter("D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\numempelados_isstect.txt");

            // write the string to the file
            writer.write("************************ \n");

            int con = 1;

            Pageable pageable = null;
            int page = 0;
            int size = 250;

            for (CatEmpleadoBase tmpFil : datosEmpleados) {

                List<EmpleadoEntity> list = empleadoRepository
                        .findAllByNumeroEmpleado(tmpFil.getNumeroEmpleado().replace(".0", ""));

                if (list.size() > 0) {

                    Date fechaAltaT = null;
                    Date fechaBajaT = null;
                    int quinceIni = 0;
                    int quincefin = 0;

                    try {
                        SimpleDateFormat myFormat = new SimpleDateFormat("yyyy-MM-dd");
                        String fechaalta = tmpFil.getFechaAlta().replace(".", "").replace("E7", "");
                        System.out.println("getFechaAlta" + fechaalta);
                        if (fechaalta.length() > 7) {
                            fechaAltaT = myFormat.parse(fechaalta.substring(0, 4) + "-" +
                                    fechaalta.substring(4, 6) + "-" +
                                    fechaalta.substring(6, 8));

                            quinceIni = Utilerias.calcularQuincena(LocalDate.of(fechaAltaT.getYear(),
                                    fechaAltaT.getMonth() + 1, fechaAltaT.getDate()));

                            String comodin = "0";
                            if (quinceIni > 9) {
                                comodin = "";
                            }
                            quinceIni = Integer.parseInt(fechaalta.substring(0, 4) + comodin + quinceIni);

                        }

                        String fechabaja = tmpFil.getFechaBaja().replace(".", "").replace("E7", "");
                        if (fechabaja.length() > 7) {
                            fechaBajaT = myFormat.parse(fechabaja.substring(0, 4) + "-" +
                                    fechabaja.substring(4, 6) + "-" +
                                    fechabaja.substring(6, 8));

                            quincefin = Utilerias.calcularQuincena(LocalDate.of(fechaBajaT.getYear(),
                                    fechaBajaT.getMonth() + 1, fechaBajaT.getDate()));
                            String comodin = "0";
                            if (quincefin > 9) {
                                comodin = "";
                            }

                            quincefin = Integer.parseInt(fechabaja.substring(0, 4) + comodin + quincefin);
                        }

                    } catch (ParseException e) {
                        log.error("Error transformando fechas num empleado:: " + tmpFil.getNumeroEmpleado());
                        e.printStackTrace();
                    }

                    // busca el id Cat puesto con los datos de cateroris cve federal y puesto
                    List<NominaMotorCatPuestoEntity> listPueot = motorNCatPuestoRepository
                            .listarCatPuesto(tmpFil.getCategoria(), tmpFil.getClaveFederal(), tmpFil.getPuesto());

                    if (listPueot == null || listPueot.size() == 0) {

                        writer.write(con + " " + tmpFil.toString() + " \n");
                        writer.write(" \n");
                        con++;
                    } else {
                        NominaMotorCatPuestoEntity puesto = listPueot.get(0);

                        for (EmpleadoEntity empTmp : list) {
                            List<NominaMotorEmpladoPlazaEntity> listPlazas = nominaMotorEmpPlazaRepository
                                    .findAllByEmpleadoId(empTmp.getIdNumeroEmpleado());

                            for (NominaMotorEmpladoPlazaEntity plaz : listPlazas) {

                                Optional<NominaMotorPlazaEntity> plaza = nominaMotorPlazaRepository
                                        .findById(plaz.getPlazaId());

                                if (plaza.isPresent()) {
                                    if (plaza.get().getPuesto().getId() == puesto.getId()) {
                                        plaz.setFechaInicio(fechaAltaT);
                                        plaz.setFechaFin(fechaBajaT);

                                        plaz.setPeriodoInicio(quinceIni);
                                        if (fechaBajaT != null)
                                            plaz.setPeriodoFin(quincefin);

                                        nominaMotorEmpPlazaRepository.save(plaz);
                                        System.out.println(
                                                "Salvamos la plaza empleado , alta : " + fechaAltaT + "" + quinceIni);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            System.out.println("Termina HOJA " + page);
            writer.close();

        } catch (

        Exception e) {
            log.error("Error : {}", e.getMessage(), e);

        }

        log.info("#### TERMINA PROCESO ####");
        return true;

    }

    public Boolean processUpdateTipoNom(String id) {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        int u = 0;
        List<CatEmpleadoBase> datosEmpleados = redfFile.getEmpleadosBuroFile(id);

        try {

            System.out.println("datosEmpleados size :" + datosEmpleados.size());
            List<String> listFaltantes = new ArrayList();

            List<Long> listPresent = new ArrayList();

            int con = 1;
            int repetido = 0;
            for (CatEmpleadoBase tmp : datosEmpleados) {

                // revisamos si existe la clave federal en base de datos
                Optional<MotorNominaClaveFederalCatEntity> tmpCveFec = motorNomiClaveFederalRepo
                        .findByCvefed(tmp.getClaveFederal());
                if (!tmpCveFec.isPresent()) {

                }
                // revisamos si existe la puesto en base de datos
                Optional<MotorNominaPuestoCatEntity> tmpPuestoC = puestoRepository.findByName(tmp.getPuesto());
                if (!tmpPuestoC.isPresent()) {

                }
                // revisamos si existe la categoria en base de datos
                Optional<MotorNominaCategoriaCatEntity> tmpCat = motorNomiCategoryRepo.findByName(tmp.getCategoria());
                if (!tmpCat.isPresent()) {

                }

                List<NominaMotorCatPuestoEntity> listPuesto = motorNCatPuestoRepository
                        .listarCatPuesto(tmp.getCategoria(), tmp.getClaveFederal(), tmp.getPuesto());

                if (listPuesto.size() == 0) {
                    System.out.println("Insertar CatPuesto ...{" + tmp.getCategoria() + "-" + tmp.getClaveFederal()
                            + "-" + tmp.getPuesto() + "}");
                    listFaltantes.add(tmp.getCategoria() + "-" + tmp.getClaveFederal() + "-" + tmp.getPuesto());

                } else {

                    System.out.println("Update CatPuesto ...{" + tmp.getCategoria() + "-" + tmp.getClaveFederal() + "-"
                            + tmp.getPuesto() + "}");

                    for (NominaMotorCatPuestoEntity puestoCt : listPuesto) {
                        if (listPresent.isEmpty()) {
                            listPresent.add(puestoCt.getId());
                        } else {
                            boolean encontrado = listPresent.contains(puestoCt.getId());
                            if (encontrado) {
                                System.out.println("Valor repetido");
                                repetido++;
                            } else {
                                listPresent.add(puestoCt.getId());
                                System.out.println("Valor se inserta");
                            }

                        }
                        // puestoCt.setTipoNomina( tmp.getTipoNomina() );
                        // motorNCatPuestoRepository.save(puestoCt);
                    }
                }
                // ************************************************
            }
            System.out.println("Size faltantes: " + listFaltantes.size());

            System.out.println("Size Presentes: " + listPresent.size());

            System.out.println("Size repetido: " + repetido);

        } catch (Exception e) {
            log.error("Error al procesar el  archivo: {}", e.getMessage(), e);

        }

        return true;

    }

    public Boolean processUpdateEmpleadosPlazas(String id) {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        int u = 0;
        List<CatEmpleadoBase> datosEmpleados = redfFile.getEmpleadosBuroFile(id);

        FileWriter writer = null;
        try {
            writer = new FileWriter(
                    "D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\empladosBuroFile" + id + "_01_0609.txt");
            // write the string to the file
            writer.write("************************ \n");

            int con = 1;
            for (CatEmpleadoBase tmp : datosEmpleados) {

                // revisamos si existe la clave federal en base de datos
                Optional<MotorNominaClaveFederalCatEntity> tmpCveFec = motorNomiClaveFederalRepo
                        .findByCvefed(tmp.getClaveFederal());
                if (!tmpCveFec.isPresent()) {
                    MotorNominaClaveFederalCatEntity tmpCveFecT = new MotorNominaClaveFederalCatEntity(
                            tmp.getClaveFederal());
                    motorNomiClaveFederalRepo.save(tmpCveFecT);
                    writer.write("Nuevo clvfed : " + tmp.getClaveFederal() + "\n");
                }
                // revisamos si existe la puesto en base de datos
                Optional<MotorNominaPuestoCatEntity> tmpPuestoC = puestoRepository.findByName(tmp.getPuesto());
                if (!tmpPuestoC.isPresent()) {
                    MotorNominaPuestoCatEntity tmpPuestoT = new MotorNominaPuestoCatEntity(tmp.getPuesto());
                    puestoRepository.save(tmpPuestoT);
                    writer.write("Nuevo puesto : " + tmp.getClaveFederal() + "\n");
                }
                // revisamos si existe la categoria en base de datos
                Optional<MotorNominaCategoriaCatEntity> tmpCat = motorNomiCategoryRepo.findByName(tmp.getCategoria());
                if (!tmpCat.isPresent()) {
                    MotorNominaCategoriaCatEntity tmpCatT = new MotorNominaCategoriaCatEntity(tmp.getCategoria());
                    motorNomiCategoryRepo.save(tmpCatT);
                    writer.write("Nuevo categoria : " + tmp.getCategoria() + "\n");
                }

                List<NominaMotorCatPuestoEntity> listPuesto = motorNCatPuestoRepository
                        .listarCatPuesto(tmp.getCategoria(), tmp.getClaveFederal(), tmp.getPuesto());

                if (listPuesto.size() == 0) {
                    System.out.println("CatPuesto ...{" + tmp.getCategoria() + "-" + tmp.getClaveFederal() + "-"
                            + tmp.getPuesto() + "}");

                    if (tmp.getCategoria().isEmpty()) {
                        System.out.println("insertado vacio ");
                        motorNCatPuestoRepository.insertCatPuesto2((748), tmp.getClaveFederal(), tmp.getPuesto());
                    } else {
                        motorNCatPuestoRepository.insertCatPuesto(tmp.getCategoria(), tmp.getClaveFederal(),
                                tmp.getPuesto());
                    }
                }
                // ************************************************** *//
                // actualizamos centros de trabajo
                Optional<MotorNominaCentroTrabajoEntity> cctTmp = notorNominaCentroTrabajoRepository
                        .findByClaveCct(tmp.getCentroTrabajo());

                if (cctTmp.isPresent()) {
                    MotorNominaCentroTrabajoEntity centro = cctTmp.get();

                    centro.setNombre(tmp.getNombreCct());
                    centro.setSerreg(tmp.getRegionCct());

                    int idTipoCCt = asTipoCctValue(tmp.getTipoCct());
                    centro.setTipoCctId(idTipoCCt);
                    notorNominaCentroTrabajoRepository.save(centro);
                } else {
                    MotorNominaCentroTrabajoEntity centro = new MotorNominaCentroTrabajoEntity();

                    centro.setClaveCct(tmp.getCentroTrabajo());
                    centro.setNombre(tmp.getNombreCct());
                    centro.setSerreg(tmp.getRegionCct());

                    int idTipoCCt = asTipoCctValue(tmp.getTipoCct());
                    centro.setTipoCctId(idTipoCCt);
                    notorNominaCentroTrabajoRepository.save(centro);

                    writer.write("Nuevo CCT : " + tmp.getCentroTrabajo() + " " + tmp.getNombreCct() + "\n");

                }

                // ************************************************** *//
                List<EmpleadoEntity> list = empleadoRepository
                        .findAllByNumeroEmpleado(tmp.getNumeroEmpleado().replace(".0", ""));
                if (list.size() > 0) {
                    // Empleado localizado -- Actualizar
                    for (EmpleadoEntity empTmp : list) {

                        SimpleDateFormat myFormat = new SimpleDateFormat("yyyy-MM-dd");
                        Date fechaBajaT = null;
                        Date fechaAltaT = null;
                        Date fechaQuinqT = null;
                        // actualizamos las fechas de los que tengan baja y quinquenio
                        try {

                            String fechaTmp1 = tmp.getFechaAlta().replace(".", "").replace("E7", "");
                            // System.out.println("getFechaAlta" + fechaTmp1 );
                            if (fechaTmp1.length() > 7) {
                                fechaAltaT = myFormat.parse(fechaTmp1.substring(0, 4) + "-" +
                                        fechaTmp1.substring(4, 6) + "-" +
                                        fechaTmp1.substring(6, 8));
                            }

                            String fechaTmp2 = tmp.getFechaBaja().replace(".", "").replace("E7", "");
                            if (fechaTmp2.length() > 7) {
                                fechaBajaT = myFormat.parse(fechaTmp2.substring(0, 4) + "-" +
                                        fechaTmp2.substring(4, 6) + "-" +
                                        fechaTmp2.substring(6, 8));
                            }

                            String fechaTmpq = tmp.getFechaQuinquenio().replace(".", "").replace("E7", "");
                            if (fechaTmpq.length() > 7) {
                                fechaQuinqT = myFormat.parse(fechaTmpq.substring(0, 4) + "-" +
                                        fechaTmpq.substring(4, 6) + "-" +
                                        fechaTmpq.substring(6, 8));
                            }

                        } catch (Exception es) {
                            log.error("Transformando fechas", es);
                        }

                        // empTmp.setFechaBaja(fechaBajaT);
                        empTmp.setFechaBaja(fechaBajaT);
                        empTmp.setFechaQuinquenio(fechaQuinqT);
                        empTmp.setCURP(tmp.getCURP());
                        empTmp.setNSS(tmp.getNss());

                        // actualizamos los datos del regimen de IsssteZac
                        Optional<RegimenIssteZacEntity> regTemp = regIssteZazRepo.findByNombre(tmp.getIsttezac());
                        if (regTemp.isPresent()) {
                            empTmp.setRegimenIssteczac(regTemp.get());
                        }
                        // actualizamos los datos en empleado
                        empleadoRepository.save(empTmp);

                        // buscamos la plaza del empleado por cat, clv fed, puesto
                        System.out.println("Empledo ID : " + empTmp.getIdNumeroEmpleado());
                        List<NominaMotorEmpladoPlazaEntity> listPlazas = nominaMotorEmpPlazaRepository
                                .findAllByEmpleadoId(empTmp.getIdNumeroEmpleado());

                        if (listPlazas != null && listPlazas.size() > 0) {
                            for (NominaMotorEmpladoPlazaEntity plazEmpl : listPlazas) {
                                Long idPla = plazEmpl.getPlazaId();
                                Optional<NominaMotorPlazaEntity> plaDb = nominaMotorPlazaRepository.findById(idPla);
                                if (plaDb.isPresent()) {
                                    NominaMotorCatPuestoEntity pustoPlaz = plaDb.get().getPuesto();

                                    Optional<NominaMotorCatPuestoEntity> puestoTmp = motorNCatPuestoRepository
                                            .getCatPuesto(tmp.getCategoria(), tmp.getClaveFederal(), tmp.getPuesto());

                                    if (puestoTmp.isPresent()) {
                                        if (pustoPlaz.getId() == puestoTmp.get().getId()) {
                                            // se actualizan los datos sobre esta plaza
                                            plazEmpl.setFechaInicio(fechaAltaT);
                                            plazEmpl.setFechaFin(fechaBajaT);

                                            nominaMotorEmpPlazaRepository.save(plazEmpl);

                                            System.out.println("Empleado Plaza save");
                                        }
                                    } else {
                                        throw new IllegalArgumentException(
                                                "Categorio no presente: " + tmp.getCategoria() + " "
                                                        + tmp.getClaveFederal() + " " + tmp.getPuesto());
                                    }

                                } else {
                                    throw new IllegalArgumentException("Plaza no presente: " + idPla);
                                }
                            }
                        }

                        // datos de la filiacion a actualizar
                        Optional<TEFiliacionEntity> filiacion = teFiliacionRepository.findById(empTmp.getFiliacionId());
                        if (filiacion.isPresent()) {
                            TEFiliacionEntity filiacionDb = filiacion.get();

                            filiacionDb.setCuentaClabe(tmp.getClabe());
                            filiacionDb.setBanco(tmp.getBanco());
                            try {
                                teFiliacionRepository.save(filiacionDb);
                                System.out.println("Filiacion save");
                            } catch (Exception ex) {
                                log.error("no fue posible guardar filiacion id: " + empTmp.getFiliacionId() + " "
                                        + tmp.getClabe() + " " + tmp.getBanco());
                            }
                        }

                    }

                } else {
                    // empleado nuevo, insertar.

                    /*
                     * EmpleadoEntity empleado = new EmpleadoEntity();
                     * empleado.setNumeroEmpleado(tmp.getNumeroEmpleado().replace(".0", ""));
                     * empleado.setNSS(tmp.getNss().replace("-", ""));
                     * empleado.setCURP(tmp.getCURP());
                     * empleado.setEstadoCivilId("1");
                     * int g = 7;
                     * if(tmp.getGenero().equals("F")){g = 6;} else {g = 5;}
                     * empleado.setGeneroId(g);
                     * //empleado.setFiliacionId(tmp.getId());
                     * PersonaEntity person = new PersonaEntity();
                     * person.setNombre(tmp.getNOMBRE());
                     * person.setPrimerApellido(tmp.getAP_PATERNO());
                     * person.setSegundoApellido(tmp.getAP_MATERNO());
                     * person.setRfc(tmp.getRFC());
                     * person.setRfcAnterior(tmp.getRfcAnterior());
                     * 
                     * personaRepository.saveAndFlush(person);
                     * 
                     * empleado.setPersona(person);
                     * 
                     * empleado.setNivelMaximoDeEstudiosId("1");
                     */
                    System.out.println("guardar empleado :" + tmp.getNumeroEmpleado() + " persona id " + tmp.getCURP());

                    writer.write(tmp.getNumeroEmpleado() + " " + tmp.getCentroTrabajo() + " " + tmp.getPuesto() + " "
                            + tmp.getCURP());
                    writer.write("\n");

                    // empleadoRepository.save(empleado);

                }
            }
            writer.close();

        } catch (Exception e) {
            log.error("Error al escribir el  archivo: {}", e.getMessage(), e);

        }

        return true;

    }

    static int asTipoCctValue(String anyValue) {

        return switch (anyValue) {
            case "C" -> 2;
            case "N" -> 3;
            case "T" -> 4;
            case "P" -> 5;
            case "S" -> 6;
            case "B" -> 7;
            case "E" -> 8;
            default -> 1;
        };
    }

    public Boolean processFaltantesEmpleados() {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        int u = 0;
        List<CatEmpleadoBase> datosEmpleados = redfFile.getEmpleadosFechas();

        FileWriter writer;
        try {
            writer = new FileWriter("D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\numempelados_isstect.txt");

            // write the string to the file
            writer.write("************************ \n");

            int con = 1;
            for (CatEmpleadoBase tmp : datosEmpleados) {
                System.out.println("No Emp ::: " + tmp.getNumeroEmpleado() + " -- "
                        + tmp.getNumeroEmpleado().replace(".0", "") + " -- " + tmp.getIsttezac());

                List<EmpleadoEntity> list = empleadoRepository
                        .findAllByNumeroEmpleado(tmp.getNumeroEmpleado().replace(".0", ""));

                if (list == null || list.size() == 0) {
                    writer.write(con + " " + tmp.getNumeroEmpleado().replace(".0", "") + "  " + tmp.getRFC() + " \n");
                    con++;
                }
            }
            writer.close();

        } catch (IOException e) {
            log.error("Error al escribir el  archivo: {}", e.getMessage(), e);

        }

        return true;

    }

    public Boolean processFechasNominaEmpleados2() {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        int u = 0;
        List<CatEmpleadoBase> datosEmpleados = redfFile.getEmpleadosFechas();

        FileWriter writer;
        try {
            writer = new FileWriter("D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\numempelados_isstect.txt");

            // write the string to the file
            writer.write("************************ \n");

            int con = 1;
            for (CatEmpleadoBase tmp : datosEmpleados) {
                System.out.println("No Emp ::: " + tmp.getNumeroEmpleado() + " -- "
                        + tmp.getNumeroEmpleado().replace(".0", "") + " -- " + tmp.getIsttezac());

                // writer.write(tmp.getNumeroEmpleado()+ " -- "
                // +tmp.getNumeroEmpleado().replace(".0", "")+" -- "+tmp.getIsttezac());

                List<EmpleadoEntity> list = empleadoRepository
                        .findAllByNumeroEmpleado(tmp.getNumeroEmpleado().replace(".0", ""));

                if (list.size() > 0) {
                    for (EmpleadoEntity empTmp : list) {

                        Optional<RegimenIssteZacEntity> regTemp = regIssteZazRepo.findByNombre(tmp.getIsttezac());

                        writer.write(" isPresent ::: " + regTemp.isPresent());
                        if (regTemp.isPresent()) {
                            empTmp.setRegimenIssteczac(regTemp.get());
                            writer.write(" isPresent ::: " + regTemp.get().getId());
                        } else {
                            regTemp = regIssteZazRepo.findById(1);

                            empTmp.setRegimenIssteczac(regTemp.get());
                            writer.write(" is NOT Present ::: " + regTemp.get().getId());
                        }

                        empleadoRepository.save(empTmp);
                        writer.write(" \n ");
                    }
                } else {
                    writer.write(" no localizado \n ");
                }
            }
            writer.close();

        } catch (IOException e) {
            log.error("Error al escribir el  archivo: {}", e.getMessage(), e);

        }

        return true;

    }

    public Boolean processFechasNominaEmpleados() {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        int u = 0;
        List<CatEmpleadoBase> datosEmpleados = redfFile.getEmpleadosFechas02();

        FileWriter writer;
        try {
            writer = new FileWriter("D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\numempelados_isstect_2508.txt");

            // write the string to the file
            writer.write("************************ \n");

            int con = 1;
            for (CatEmpleadoBase tmp : datosEmpleados) {

                List<EmpleadoEntity> list = empleadoRepository
                        .findAllByNumeroEmpleado(tmp.getNumeroEmpleado().replace(".0", ""));

                // writer.write(" " + con++);
                // System.out.println("No Emp ::: " + tmp.getNumeroEmpleado().replaceAll(".0",
                // "") );
                // System.out.println(" regIssteZaz::: " + tmp.getIsttezac() );

                // writer.write(" regIssteZaz::: " + tmp.getIsttezac());

                if (list.size() > 0) {

                    for (EmpleadoEntity empTmp : list) {

                        Optional<RegimenIssteZacEntity> regTemp = regIssteZazRepo.findByNombre(tmp.getIsttezac());

                        /*
                         * writer.write(" isPresent ::: " + regTemp.isPresent());
                         * if(regTemp.isPresent()){
                         * empTmp.setRegimenIssteczac(regTemp.get());
                         * writer.write(" isPresent ::: " + regTemp.get().getId());
                         * } else {
                         * regTemp = regIssteZazRepo.findById(1);
                         * 
                         * empTmp.setRegimenIssteczac(regTemp.get());
                         * writer.write(" is NOT Present ::: " + regTemp.get().getId());
                         * }
                         */

                        // EmpleadoEntity empTmp = empleDB.get();

                        /**** omitimos datos de actualizacion de fechas para actualizar el isttezac */

                        // empTmp.getPersona().setRfcAnterior(tmp.getRfcAnterior());

                        SimpleDateFormat myFormat = new SimpleDateFormat("yyyy-MM-dd");
                        Date fechaSepT = null;
                        Date fechaAltaT = null;
                        Date fechaBajaT = null;
                        Date fechaQuinqT = null;

                        // System.out.println(tmp.getFechaSep() +" -- "+ tmp.getFechaAlta()+" -- "+
                        // tmp.getFechaBaja() +" -- "+ tmp.getFechaQuinquenio());
                        System.out.println(tmp.getFechaSep().replace(".", "").replace("E7", "") + " -- "
                                + tmp.getFechaAlta() + " -- " + tmp.getFechaBaja() + " -- " + tmp.getFechaQuinquenio());
                        try {
                            String fechaTmp = tmp.getFechaSep().replace(".", "").replace("E7", "");
                            System.out.println("getFechaSep" + fechaTmp);
                            if (fechaTmp.length() > 7) {
                                fechaSepT = myFormat.parse(fechaTmp.substring(0, 4) + "-" +
                                        fechaTmp.substring(4, 6) + "-" +
                                        fechaTmp.substring(6, 8));
                            }

                            String fechaTmp1 = tmp.getFechaAlta().replace(".", "").replace("E7", "");
                            System.out.println("getFechaAlta" + fechaTmp1);
                            if (fechaTmp1.length() > 7) {
                                fechaAltaT = myFormat.parse(fechaTmp1.substring(0, 4) + "-" +
                                        fechaTmp1.substring(4, 6) + "-" +
                                        fechaTmp1.substring(6, 8));
                            }

                            String fechaTmp2 = tmp.getFechaBaja().replace(".", "").replace("E7", "");
                            if (fechaTmp2.length() > 7) {
                                fechaBajaT = myFormat.parse(fechaTmp2.substring(0, 4) + "-" +
                                        fechaTmp2.substring(4, 6) + "-" +
                                        fechaTmp2.substring(6, 8));
                            }

                            String fechaTmpq = tmp.getFechaQuinquenio().replace(".", "").replace("E7", "");
                            if (fechaTmpq.length() > 7) {
                                fechaQuinqT = myFormat.parse(fechaTmpq.substring(0, 4) + "-" +
                                        fechaTmpq.substring(4, 6) + "-" +
                                        fechaTmpq.substring(6, 8));
                            }
                        } catch (ParseException e) {
                            log.error("Error transformando fechas num empleado:: " + tmp.getNumeroEmpleado());
                            e.printStackTrace();
                        }

                        /// System.out.println(fechaSepT +" -- "+ fechaAltaT+" -- "+ fechaBajaT +" -- "+
                        /// fechaQuinqT);

                        empTmp.setFechaSep(fechaSepT);
                        empTmp.setFechaAlta(fechaAltaT);
                        empTmp.setFechaBaja(fechaBajaT);
                        empTmp.setFechaQuinquenio(fechaQuinqT);

                        empleadoRepository.save(empTmp);
                        // writer.write(" \n " );
                        // }
                    }
                } else {
                    writer.write(" NO " + con + " ");
                    writer.write("No Emp ::: " + tmp.getNumeroEmpleado().replaceAll(".0", ""));
                    writer.write(" no localizado \n ");
                    con++;
                }
            }

            writer.close();

        } catch (IOException e) {
            log.error("Error al escribir el  archivo: {}", e.getMessage(), e);

        }
        log.info(" datosEmpleados :: " + datosEmpleados.size());
        log.info(" datos actualizados :: " + u);
        log.info("Termina proceso de actualizacion tipo Nomina Empleado.");

        return true;
    }

    public ResponseEntity<?> generaPDFJustificante(DatosRequestJustificante request) {
        try {

            String rutaDestino = BASE_STORAGE_PATH;
            String cuerpo = leerArchivoJustificante();

            String pattern = "dd/MM/yyyy";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
            String fechaHoy = simpleDateFormat.format(new Date());
            String fechaHoyStr = convertirFechaEnLetras(fechaHoy);

            cuerpo = cuerpo.replaceAll("#MOTIVO#", request.getMotivo());

            // Inserta la fecha del documento convertida a texto.
            cuerpo = cuerpo.replaceAll("#FECHA#", fechaHoyStr);

            String folioJustificante = folioService.generarFolioJustificante("7", request.getPrefijo(),
                    request.getRfc());
            cuerpo = cuerpo.replaceAll("#FOLIO#", folioJustificante);

            // String folioGenerado = folioService.generarFolio(TipoFolio.FUP.getId());
            // cuerpo = cuerpo.replaceAll("#FOLIO#", folioGenerado);
            BarcodeGenerator barcodeGenerator = new BarcodeGenerator();
            byte[] codeB = barcodeGenerator.generateBarcode(folioJustificante, 300, 100);
            // Convertir a Base64
            String base64Image = convertByteArrayToBase64(codeB);
            // Generar la etiqueta HTML
            String htmlImage = "<img src=\"data:image/png;base64," + base64Image
                    + "\" alt=\"code\" name=\"Shape8\" align=\"left\" hspace=\"12\" width=\"491\" height=\"68\" ></img>";

            cuerpo = cuerpo.replaceAll("#IMAGEN_FOLIO#", htmlImage);

            // RFC .
            cuerpo = cuerpo.replaceAll("#RFC#", request.getRfc());

            // Primer apellido del empleado.
            cuerpo = cuerpo.replaceAll("#PRIEMRAPELLIDO#", request.getP_apellido());

            // Segundo apellido del empleado.
            cuerpo = cuerpo.replaceAll("#SEGUNDOAPELLIDO#", request.getS_apellido());

            // Nombres del empleado.
            cuerpo = cuerpo.replaceAll("#NOMBRES#", request.getNombres());

            // Carga.
            cuerpo = cuerpo.replaceAll("#CARGA#", request.getCarga());

            // Adscripción:.
            cuerpo = cuerpo.replaceAll("#ADSCRIPCION#", request.getAdscripcion());

            // Centro de trabajo
            cuerpo = cuerpo.replaceAll("#CENTROTRABAJO#", request.getCct());

            // Jefe Inmediato
            cuerpo = cuerpo.replaceAll("#JEFE#", request.getJefe());

            // Total bruto asignado en compensación.
            cuerpo = cuerpo.replaceAll("#HORAINICIO#", request.getHora_inicio());

            // Monto del impuesto aplicado a la compensación.
            cuerpo = cuerpo.replaceAll("#HORAFIN#", request.getHora_fin());

            String nombreArchivo = folioJustificante + ".pdf";
            // String pathCompleto = rutaDestino + "/" + nombreArchivo;
            String pathCompleto = nombreArchivo;
            HtmlToPdfConverter converter = new HtmlToPdfConverter();
            converter.converter(cuerpo, pathCompleto);

            String rutaDocumento = rutaDestino + "/" + nombreArchivo;

            Path carpeta = Paths.get(BASE_STORAGE_PATH,
                    "documentos_temporales");

            Files.createDirectories(carpeta);

            Path destino = carpeta.resolve(nombreArchivo);
            Files.move(Path.of(pathCompleto), destino, StandardCopyOption.REPLACE_EXISTING);

            if (rutaDocumento == null || rutaDocumento.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("La ruta del documento no está disponible para el ID: " + folioJustificante);
            }

            try {

                if (!Files.exists(destino)) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("El archivo no existe en la ruta: " + rutaDocumento);
                }

                byte[] pdfBytes = Files.readAllBytes(destino);

                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + destino.getFileName().toString() + "\"")
                        .body(pdfBytes);
            } catch (IOException e) {
                log.error("Error al leer el archivo: {}", e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error al leer el archivo.");
            }

            // return ResponseEntity.ok("PDF generado exitosamente en: " + pathCompleto);

        } catch (Exception e) {
            // Si ocurre cualquier excepción (lectura de HTML, conversión a PDF, acceso a
            // disco, etc.), se captura aquí.

            // Se registra un log de error detallado para debugging, incluyendo el
            // stacktrace completo.
            log.error("Error al generar PDF para Justificante: {}", e.getMessage(), e);

            // Se retorna una respuesta HTTP 500 con el mensaje de error al cliente o
            // consumidor del servicio.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al generar PDF del Justificante: " + e.getMessage());
        }

    }

    public static String convertByteArrayToBase64(byte[] imageBytes) {
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    public String leerArchivoJustificante() {
        Resource resource = resourceLoader.getResource("classpath:reportes/justificanteSeduzac_v3.html");

        // resourceLoader.getResource("D:/Proyectos
        // FLOLOP/opt/justificanteSeduzac_v3.html");
        // resourceLoader.getResource("classpath:reportes/justificanteSeduzac_v3.html");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            StringBuilder contenido = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                contenido.append(linea).append("\n");
            }

            // Mostrar el contenido leído en consola para depuración
            System.out.println("========== INICIO DEL ARCHIVO justificanteSeduzac.html ==========");
            System.out.println(contenido.toString());
            System.out.println("=========== FIN DEL ARCHIVO justificanteSeduzac.html =============");

            return contenido.toString();

        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo HTML", e);
        }
    }

    
    public String leerArchivoPreNomina() {
        Resource resource = resourceLoader.getResource("classpath:reportes/reportePrenomina_v2.html");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            StringBuilder contenido = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                contenido.append(linea).append("\n");
            }

            // Mostrar el contenido leído en consola para depuración
            System.out.println("========== INICIO DEL ARCHIVO reportePrenomina.html ==========");
            System.out.println(contenido.toString());
            System.out.println("=========== FIN DEL ARCHIVO reportePrenomina.html =============");

            return contenido.toString();

        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo HTML", e);
        }
    }


     public String generarHtmlBody( Page<NominaMotorTotalesDTO> resultado , String fecha) {
        StringBuilder sb = new StringBuilder();

        if (resultado != null && !resultado.isEmpty()) {

            

            int recibos = resultado.getContent().size();
            Iterator<NominaMotorTotalesDTO> nomIterator = resultado.getContent().iterator();

            List<NominaMotorTotalesDTO> listRegist = resultado.getContent();

            //    int paginas = (recibos / 5 ) + ( (recibos % 2) == 0 ? 0 : 1) ;
            //    int modulo =  (recibos % 2) == 0 ? 0 : 1;
            //      System.out.println(  "nummero   pag " +paginas ) ;
                
                int pagConse = 0;

                /*Collections.sort(listRegist, new Comparator<NominaMotorTotalesDTO>() {
                    @Override
                    public int compare(NominaMotorTotalesDTO obj1, NominaMotorTotalesDTO obj2) {
                        return obj1.getClaveCct().compareTo(obj2.getClaveCct());
                    }
                }); */

                List<NominaMotorTotalesDTO> listModifica = new ArrayList<>(listRegist);

                listModifica.sort((obj1, obj2) -> obj2.getClaveCct().compareTo(obj1.getClaveCct()));

                List<Integer> tamanos = new ArrayList();
                int co = 0;
                String prev= listModifica.get(0).getClaveCct();
                
                for(NominaMotorTotalesDTO  nxt : listModifica){
                //    System.out.println(  "nxt.getClaveCct() " +nxt.getClaveCct() ) ;    
                    if( prev.equals(nxt.getClaveCct())){
                        co++;
                    } else {
                        tamanos.add(co);
                        co = 1;
                        prev = nxt.getClaveCct();
                    }
                }
                if(co!= 0){
                    tamanos.add(co);
                }

                System.out.println(  "tamanos List " +tamanos.size() ) ;    
                System.out.println(  "tamanos List " +tamanos.toString() ) ;    

            int contTotal = 0;
            for(Integer tm: tamanos){
                int registros = 0;
                int paginas = (tm / 6 )  ; // + ( (tm % 2) == 0 ? 0 : 1)
                int modulo =  (tm % 6); //  == 0 ? 0 : 1;
                //System.out.println(  "numero   pag " +paginas ) ;
                //System.out.println(  "mod " + modulo ) ;
                //System.out.println(  "pag " + ( paginas + (modulo==0?0:1) ) ) ;

                totalLiguido = BigDecimal.ZERO;

                int nTam = tm + contTotal;
                for(int ii = contTotal ; ii < nTam; ii++){
                   // System.out.println("*** "+ contTotal);
                    if(registros == 0){
                        // insertamos el encabezado
                        sb.append("<div class=\"no-break\"> ");
                        sb.append( generarHtmlEncabezado( fecha, pagConse++ ) );
                    }

                    NominaMotorTotalesDTO registro = listModifica.get(ii);
                    sb.append( generarHtmlEmpleado( registro ) ) ;
                    registros++;

                    totalLiguido = totalLiguido.add( registro.getTotalNeto() );

                    if(registros == 6){
                        registros=0; // reiniciamos para colocar el encabezado
                        sb.append("</div>"); 
                       /*  sb.append("<p lang=\"es-ES\" class=\"western\">");
                            sb.append("<br/>&nbsp;.<br/>&nbsp;.");
                            sb.append("<div class=\"linea-punteada\" style=\"width: 100%;\"></div>");
                        sb.append("</p>"); 
                        */
                    }

                    contTotal++;
                } // end for 

                int restan = (tm % 6);
                System.out.println(  "restan   " +restan ) ;   
                if( restan  == 0 )    {
                    // agregamos una hoja final
                    System.out.println(  "modulo cero   " +restan ) ; 
                    sb.append("<div class=\"no-break\"> ");
                    sb.append( generarHtmlEncabezado( fecha, pagConse++ ) );

                    for( int i = 0; i < 6 ; i++ ){
                            sb.append( generarHtmlEmpleadoVacio () );
                    }
                //    sb.append( generarHtmlEmpleadoVacio () );

                } else {
                    if(restan < 6){
                        // agregagamos n registros vacios (5 - restan ) menos uno para el liquido
                        for( int i = 0; i < (6 - (restan  +1 ) ); i++ ){
                            sb.append( generarHtmlEmpleadoVacio () );
                        }
                    }
                   /*  } else {
                        // agregamos n registros vacios ( restan )  menos uno para el liquido
                        for( int i = 0; i < ( 5 - (restan + 1 ) ); i++ ){
                            sb.append( generarHtmlEmpleadoVacio () );
                        }
                    }*/
                }

                sb.append( generarHtmlFinal( tm ) );
                sb.append("</div>"); 
                
            }
            /*
                while (nomIterator.hasNext()) {
                    if(registros == 0){
                        // insertamos el encabezado
                        sb.append( generarHtmlEncabezado( fecha, pagConse++ ) );
                    }
            
                    NominaMotorTotalesDTO registro = nomIterator.next();
                    sb.append( generarHtmlEmpleado( registro ) ) ;
                    registros++;

                    totalLiguido = totalLiguido.add( registro.getTotalNeto() );

                    if(registros == 5){
                        registros=0; // reiniciamos para colocar el encabezado
                    }

                }
                if(modulo == 0)    {
                    // agregamos una hoja final
                    sb.append( generarHtmlEncabezado( fecha, pagConse++ ) );
                }
                sb.append( generarHtmlFinal( recibos ) );
            */
        }
         return sb.toString();
        }

    public String generarHtmlEncabezado( String fecha, int pagina) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div id=\"Section1\" dir=\"ltr\" gutter=\"94\" style=\"column-count: 2\">\n");
        sb.append("<table>\n");
            sb.append("<tbody>\n");
                sb.append("<tr>");
                    sb.append("<td><div style=\"width: 400px;\">")
                      .append("<p><font size=\"2\" style=\"font-size: 8pt\">").append( fecha ).append("</font></p>")
                      .append("<p><font size=\"2\" style=\"font-size: 8pt\">").append( "QUINCENA: 2025/07" ).append("</font></p>")
                      .append("</div>")
                      .append("</td>");
                    
                    sb.append("<td><div style=\"width: 400px;\">")
                      .append("<p style=\"text-align: center\"><font size=\"2\" style=\"font-size: 9pt;\">").append( "SECRETARIA DE EDUCACIÓN" ).append("</font></p>")
                      .append("<p style=\"text-align: center\"><font size=\"2\" style=\"font-size: 9pt;\">").append( "DEPARTAMENTO DE PAGOS " ).append("</font></p>")
                      .append("</div>")
                      .append("</td>");
                    
                    sb.append("<td><div style=\"width: 400px; align-self: right;\">")
                      .append("<p style=\"text-align: right; margin-right: 5px;\"><font size=\"2\" style=\"font-size: 8pt\">").append( "PAG. " ).append(pagina).append("</font></p>")
                      .append("<p style=\"text-align: right; margin-right: 5px;\"><font size=\"2\" style=\"font-size: 8pt\">").append( "HABILITADO 0" ).append("</font></p>")
                      .append("</div>")
                      .append("</td>");

                sb.append("</tr>\n");
            sb.append("</tbody>");
        sb.append("</table>");
        sb.append("</div>");

        sb.append("<div id=\"Section2\" dir=\"ltr\" >\n");
             sb.append("<p lang=\"es-ES\" class=\"western\">");
             // <!--  linea de division  -->
                sb.append("<div style=\"border-bottom: 1.5px solid black;\"> <div style=\"width: 100%;\" >");
                sb.append("</div></div>");
             sb.append("</p>");
        sb.append("</div>");

        //<!--  tabla de cabecera  -->
        sb.append("<div id=\"cabeceraTable\">\n");
             sb.append("<table>");
                 sb.append("<tbody>");
                    sb.append("<tr><font size=\"2\" style=\"font-size: 8pt\">");
                    sb.append("<td style=\"width: 90px; text-align: center;\">").append("RFC").append("</td>");
                    sb.append("<td style=\"width: 80px;\">").append("NO. EMP.").append("</td>");
                    sb.append("<td style=\"width: 190px; text-align: center;\">").append("NOMBRE").append("</td>");
                    sb.append("<td style=\"width: 90px; text-align: center;\">").append("SERVINOMINA").append("</td>");

                    sb.append("<td style=\"width: 200px; text-align: center;\">").append("PUESTO").append("</td>");
                    sb.append("<td style=\"width: 50px; text-align: center;\">").append("DESDE").append("</td>");
                    sb.append("<td style=\"width: 50px; text-align: center;\">").append("HASTA").append("</td>");
                    sb.append("<td style=\"width: 90px; text-align: center;\">").append("PERC").append("</td>");

                    sb.append("<td style=\"width: 90px; text-align: center;\">").append("DED").append("</td>");
                    sb.append("<td style=\"width: 90px; text-align: center;\">").append("NETO").append("</td>");
                    sb.append("<td style=\"width: 90px; text-align: center;\">").append("NUM. CHEQUE").append("</td>");
                    sb.append("<td style=\"width: 90px; text-align: center;\">").append("C.T.").append("</td>");

                    sb.append("</font>");
                    sb.append("</tr>");
                sb.append("</tbody>");
            sb.append("</table>");
        sb.append("</div>");

        sb.append("<div id=\"Section3\" dir=\"ltr\" >\n");
             sb.append("<p lang=\"es-ES\" class=\"western\">");
             // <!--  linea de division  -->
                sb.append("<div style=\"border-bottom: 1.5px solid black;\"> <div style=\"width: 100%;\" >");
                sb.append("</div></div>");
             sb.append("</p>");
        sb.append("</div>");

        return sb.toString();
    }    

    public String generarHtmlEmpleado(NominaMotorTotalesDTO registro) {
        StringBuilder sb = new StringBuilder();

        sb.append("<p lang=\"es-ES\" class=\"western\"> ");
            sb.append("<table>");
                 sb.append("<tbody>\n");
                    sb.append("<tr><font size=\"2\" style=\"font-size: 7pt\">");
                    sb.append("<font face=\"Calibri, sans-serif\">");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append( registro.getRfc() ).append("</td>");
                        sb.append("<td style=\"width: 80px;\">").append( registro.getNumeroEmpleado() ).append("</td>");
                        sb.append("<td style=\"width: 190px; text-align: center;\">").append(registro.getPrimerApellido() +" "+ registro.getSegundoApellido() +" "+ registro.getNombre() ).append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append("SERVINOMINA").append("</td>");

                        sb.append("<td style=\"width: 200px; text-align: center;\">").append("MAGISTERIO" ).append("<br/> ").append(registro.getDescPuesto() +" "+ registro.getDescCategoria()).append("</td>");
                        sb.append("<td style=\"width: 50px; text-align: center;\">").append( registro.getDesde() ).append("</td>");
                        sb.append("<td style=\"width: 50px; text-align: center;\">").append( registro.getHasta() ).append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append( "$" + registro.getTotalPercepciones() ).append("</td>");

                        sb.append("<td style=\"width: 90px; text-align: center;\">").append("$" + registro.getTotalDeducciones() ).append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append("$" + registro.getTotalNeto ()).append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append("NUM. CHEQUE").append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append( registro.getClaveCct() ).append("</td>");
                    sb.append("</font>");
                    sb.append("</font>");
                    sb.append("</tr>");
                sb.append("</tbody>");
            sb.append("</table>");
           
        sb.append("</p>");


        sb.append("<p lang=\"es-ES\" class=\"western\"> ");
            // <!--  linea de division punteada   -->
            sb.append("<div class=\"linea-punteada\" style=\"width: 100%;\"></div>");
        sb.append("</p>");

        // insertamos los conceptos de percepciones y deducciones del empleado
         List<NominaMotorTotalesConceptosDTO> listConceptos = registro.getConceptos();

         sb.append( generarHtmlConceptos ( listConceptos ) );
       
        return sb.toString();
    }

    public String generarHtmlConceptos(List<NominaMotorTotalesConceptosDTO> listConceptos) {
        StringBuilder sb = new StringBuilder();
        if (listConceptos != null && !listConceptos.isEmpty()) {

            int conPercep = 0;
            int conDeduc = 0;
            List<DatosHtmlConceptos> percepList = new ArrayList();
            List<DatosHtmlConceptos> deducList = new ArrayList(); 

                for(NominaMotorTotalesConceptosDTO concepto : listConceptos){
                            
                    if(concepto.getTipoConcepto().getCodigo().equals("P")){
                            DatosHtmlConceptos concepP = new DatosHtmlConceptos();
                            concepP.setClave(concepto.getClaveEstatal());
                            concepP.setMonto(concepto.getMonto().toString());
                            concepP.setDesde(concepto.getDesde() != null ? concepto.getDesde() +"" : "N/E" );
                            concepP.setHasta(concepto.getHasta() != null ? concepto.getHasta() +"" : "N/E" );

                            percepList.add(concepP);
                            conPercep++;
                    }  else if(concepto.getTipoConcepto().getCodigo().equals("D")){

                            DatosHtmlConceptos concepD = new DatosHtmlConceptos();
                            concepD.setClave(concepto.getClaveEstatal());
                            concepD.setMonto(concepto.getMonto().toString());
                            concepD.setDesde(concepto.getDesde() != null ? concepto.getDesde() +"" : "N/E" );
                            concepD.setHasta(concepto.getHasta() != null ? concepto.getHasta() +"" : "N/E" );

                            deducList.add(concepD);
                            conDeduc++;

                    }
                }

            sb.append("<p lang=\"es-ES\" class=\"western\"> ");
                sb.append("<table>");
                    sb.append("<tbody>\n");
                        sb.append("<tr>");    
                            sb.append("<td>");    
                            // Tabla para percepciones
                                sb.append("<table style=\"border-collapse: collapse;\"> ");
                                    sb.append("<tbody>\n");
                                        int cont  = 0;
                                        for(int i=0 ; i < 4 ; i++ ){
                                             sb.append("<tr style=\" border-right: 2px dotted black;\">");
                                                 sb.append("<font size=\"2\" style=\"font-size: 6pt\"> <font face=\"Calibri, sans-serif\">\n");
                                                for(int j=0; j < 5; j++){
                                                        if( cont  < conPercep){
                                                            sb.append("<td style=\"width: 30px; text-align: right; \"><b>").append( percepList.get(cont).getClave() ).append("</b></td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append( percepList.get(cont).getMonto() ).append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append( percepList.get(cont).getDesde() ).append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;");
                                                            if(j==4){
                                                                sb.append("border-right: 1px dotted black;");
                                                            }
                                                            sb.append("\">").append( percepList.get(cont).getHasta() ).append("</td>");
                                                            cont ++;
                                                        } else {
                                                            sb.append("<td style=\"width: 30px; text-align: right; \"><b>").append(".").append("</b></td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append("$").append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append(".").append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;");
                                                            if(j==4){
                                                                sb.append("border-right: 1px dotted black;");
                                                            }
                                                            sb.append("\">").append(".").append("</td>");
                                                        }
                                                }
                                             sb.append("</font> </font> </tr>\n");
                                        }
                                    sb.append("</tbody>\n");
                                sb.append("</table>\n");
                            sb.append("</td>");
                            sb.append("<td>");    
                            // Tabla para deducciones
                            sb.append("<table>\n");
                                    sb.append("<tbody>\n");
                                        int contD  = 0;
                                        for(int i=0 ; i < 4 ; i++ ){
                                             sb.append("<tr> <font size=\"2\" style=\"font-size: 6pt\"> <font face=\"Calibri, sans-serif\">\n");
                                                for(int j=0; j < 5; j++){
                                                        if( contD  < conDeduc){
                                                            sb.append("<td style=\"width: 30px; text-align: right\"><b>").append( deducList.get(contD).getClave() ).append("</b></td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append( deducList.get(contD).getMonto() ).append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append( deducList.get(contD).getDesde() ).append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append( deducList.get(contD).getHasta() ).append("</td>");
                                                            contD ++;
                                                        } else {
                                                            sb.append("<td style=\"width: 30px; text-align: right\"><b>").append(".").append("</b></td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append("$").append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append(".").append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append(".").append("</td>");
                                                        }
                                                }
                                             sb.append("</font> </font> </tr>\n");
                                        }
                                    sb.append("</tbody>\n");
                                sb.append("</table>\n");
                            sb.append("</td>");
                        sb.append("</tr>");
                sb.append("</tbody>");
            sb.append("</table>");
            sb.append("</p>");

             
        } else {

            sb.append("<p lang=\"es-ES\" class=\"western\"> ");
                sb.append("<table>");
                    sb.append("<tbody>\n");
                        sb.append("<tr>");    
                            sb.append("<td>");  
                                 sb.append("<table>\n");
                                    sb.append("<tbody>\n");
                                        sb.append("<tr>");
                                        sb.append("<td>Vacios</td>");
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
                                    sb.append("</tbody>");
                                sb.append("</table>");
                            sb.append("</td>");
                            sb.append("<td>");  
                                 sb.append("<table>\n");
                                    sb.append("<tbody>\n");
                                        sb.append("<tr>");
                                        sb.append("<td>Vacios</td>");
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
                                    sb.append("</tbody>");
                                sb.append("</table>");
                            sb.append("</td>");
                        sb.append("</tr>");
                    sb.append("</tbody>");
                sb.append("</table>");
            sb.append("</p>");
        }
        return sb.toString();
    }

    public String generarHtmlFinal(int registros){
        StringBuilder sb = new StringBuilder();
        sb.append("<p lang=\"es-ES\" class=\"western\"><br /><br />\n");
            sb.append("<table class=\"tableFin\">\n");
                sb.append("<tbody>\n");
                    sb.append("<tr class=\"trtableFin\">");
                        sb.append("<td style=\"border: 1px dotted black;\"><div style=\"width: 100px;\" >");
                            sb.append("<font size=\"2\" style=\"font-size: 7pt\"><b>");
                                sb.append("PERSONAS:");
                            sb.append(" </b></font>");
                        sb.append("</div></td>");
                        sb.append("<td style=\"border: 1px dotted black;\"><div style=\"width: 100px;\" >");
                            sb.append("<font size=\"2\" style=\"font-size: 7pt\">");
                                sb.append(registros);
                            sb.append(" </font>");
                        sb.append("</div></td>");
                        sb.append("<td style=\"border: 1px dotted black;\"><div style=\"width: 100px;\" >");
                            sb.append("<font size=\"2\" style=\"font-size: 7pt\"><b>");
                                sb.append("LIQUIDO:");
                            sb.append(" </b></font>");
                        sb.append("</div></td>");
                        sb.append("<td style=\"border: 1px dotted black;\"><div style=\"width: 100px;\" >");
                            sb.append("<font size=\"2\" style=\"font-size: 7pt\">");
                                sb.append("$ ") .append(totalLiguido.toString());
                            sb.append(" </font>");
                        sb.append("</div></td>");
                sb.append("</tr>");
                sb.append("</tbody>");
            sb.append("</table>");
        sb.append("</p>");

        sb.append("<p lang=\"es-ES\" class=\"western\">");
            // <!--  linea de division punteada   -->
            sb.append("<br/>&nbsp; <br/>");
            sb.append("<div class=\"linea-punteada\" style=\"width: 100%;\"></div>");
        sb.append("</p>");

       // sb.append( generarHtmlConceptosVacios () );
        sb.append("<p lang=\"es-ES\" class=\"western\"> <br/>&nbsp; </p>");
        
        return sb.toString();
    }

    public String generarHtmlEmpleadoVacio( ) {
        StringBuilder sb = new StringBuilder();

        sb.append("<p lang=\"es-ES\" class=\"western\"> ");
            sb.append("<table>");
                 sb.append("<tbody>\n");
                    sb.append("<tr><font size=\"2\" style=\"font-size: 7pt\">");
                    sb.append("<font face=\"Calibri, sans-serif\">");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append("&nbsp; " ).append("</td>");
                        sb.append("<td style=\"width: 80px;\">").append( "&nbsp; ." ).append("</td>");
                        sb.append("<td style=\"width: 180px; text-align: center;\">").append( "&nbsp; ." ).append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append("&nbsp; .").append("</td>");

                        sb.append("<td style=\"width: 120px; text-align: center;\">").append("&nbsp; ." ).append("<br/>").append("&nbsp; .").append("</td>");
                        sb.append("<td style=\"width: 50px; text-align: center;\">").append( "&nbsp; ." ).append("</td>");
                        sb.append("<td style=\"width: 50px; text-align: center;\">").append( "&nbsp; ." ).append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append( "&nbsp; ." ).append("</td>");

                        sb.append("<td style=\"width: 90px; text-align: center;\">").append("&nbsp; ." ).append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append("&nbsp; .").append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append("&nbsp; .").append("</td>");
                        sb.append("<td style=\"width: 90px; text-align: center;\">").append( "&nbsp; ." ).append("</td>");
                    sb.append("</font>");
                    sb.append("</font>");
                    sb.append("</tr>");
                sb.append("</tbody>");
            sb.append("</table>");
           
        sb.append("</p>");


        sb.append("<p lang=\"es-ES\" class=\"western\"> ");
            // <!--  linea de division punteada   -->
            //sb.append("<br/>&nbsp;");
            sb.append("<div class=\"linea-punteada\" style=\"width: 100%;\"></div>");
        sb.append("</p>");

       
         sb.append( generarHtmlConceptosVacios (  ) );
       
        return sb.toString();
    }

    public String generarHtmlConceptosVacios( ) {
        StringBuilder sb = new StringBuilder();
       
            sb.append("<p lang=\"es-ES\" class=\"western\"> ");
                sb.append("<table>");
                    sb.append("<tbody>\n");
                        sb.append("<tr>");    
                            sb.append("<td>");    
                            // Tabla para percepciones
                                sb.append("<table style=\"border-collapse: collapse;\"> ");
                                    sb.append("<tbody>\n");
                                      
                                        for(int i=0 ; i < 4 ; i++ ){
                                             sb.append("<tr style=\"\">");
                                                 sb.append("<font size=\"2\" style=\"font-size: 6pt\"> <font face=\"Calibri, sans-serif\">\n");
                                                for(int j=0; j < 5; j++){
                                                        
                                                            sb.append("<td style=\"width: 30px; text-align: right; \"><b>").append("&nbsp; ..").append("</b></td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append("&nbsp; ..").append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append("&nbsp; ..").append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;");
                                                            if(j==4){
                                                                sb.append("");
                                                            }
                                                            sb.append("\">").append("").append("</td>");
                                                       
                                                }
                                             sb.append("</font> </font> </tr>\n");
                                        }
                                    sb.append("</tbody>\n");
                                sb.append("</table>\n");
                            sb.append("</td>");
                            sb.append("<td>");    
                            // Tabla para deducciones
                            sb.append("<table>\n");
                                    sb.append("<tbody>\n");
                                       
                                        for(int i=0 ; i < 4 ; i++ ){
                                             sb.append("<tr> <font size=\"2\" style=\"font-size: 6pt\"> <font face=\"Calibri, sans-serif\">\n");
                                                for(int j=0; j < 5; j++){
                                                        
                                                            sb.append("<td style=\"width: 30px; text-align: right\"><b>").append("&nbsp; ..").append("</b></td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append("&nbsp; ..").append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append("&nbsp; ..").append("</td>");
                                                            sb.append("<td style=\"width: 30px; text-align: center;\">").append("&nbsp; ..").append("</td>");
                                                      
                                                }
                                             sb.append("</font> </font> </tr>\n");
                                        }
                                    sb.append("</tbody>\n");
                                sb.append("</table>\n");
                            sb.append("</td>");
                        sb.append("</tr>");
                sb.append("</tbody>");
            sb.append("</table>");
            sb.append("</p>");

            /******

        */
        return sb.toString();
    }


    public Boolean poblarUnificacionPlazas() {
        ReadFile_Plazas redfFile = new ReadFile_Plazas();

        List<DatosUnificacion> datosPlazas = redfFile.getUnificarPlazas();

        System.out.println(" *********************************** ");
        System.out.println(datosPlazas.size());

        FileWriter writer;
        try {
            writer = new FileWriter("D:\\Proyectos FLOLOP\\Documentacion\\Nomina\\faltantes.txt");

            // write the string to the file
            writer.write("************************ \n");

            for (DatosUnificacion tmp : datosPlazas) {

                Optional<NominaMotorCapitalHumanoEntity> plazCa = capitalHumanoRepo
                        .findByClavePresupuestal(tmp.getClavePrsupuestal());
                if (tmp.getClavePrsupuestal() != null && !plazCa.isPresent()) {

                    Optional<EmpleadoEntity> tc = empleadoRepository.findByRfc(tmp.getRfc());
                    if (tc.isPresent()) {

                        /*
                         * EmpleadoEntity emple = tc.get();
                         * 
                         * NominaMotorCapitalHumanoEntity plaza = new NominaMotorCapitalHumanoEntity();
                         * plaza.setNivelSueldo((int) Double.parseDouble( tmp.getNivel_sueldo() ) );
                         * plaza.setMotivo(tmp.getMotivo());
                         * plaza.setNumero(tmp.getNumero());
                         * plaza.setCod( (int) Double.parseDouble(tmp.getCod() ) );
                         * plaza.setUnidad(tmp.getUnidad());
                         * plaza.setSubUnidad(tmp.getSubUnidad());
                         * 
                         * Optional<MotorNominaClaveFederalCatEntity> cveFedDb =
                         * motorNomiClaveFederalRepo.findClaveFederalCatByCvefed(tmp.getCvefed());
                         * if(cveFedDb.isPresent()){
                         * plaza.setCvefed(cveFedDb.get());
                         * } else {
                         * MotorNominaClaveFederalCatEntity tmpCveFecT = new
                         * MotorNominaClaveFederalCatEntity(tmp.getCvefed());
                         * motorNomiClaveFederalRepo.save(tmpCveFecT);
                         * 
                         * cveFedDb =
                         * motorNomiClaveFederalRepo.findClaveFederalCatByCvefed(tmp.getCvefed());
                         * plaza.setCvefed(cveFedDb.get());
                         * }
                         * 
                         * 
                         * plaza.setHoras( (int) Double.parseDouble( tmp.getHoras() ) );
                         * plaza.setCons(tmp.getCons());
                         * plaza.setClavePresupuestal(tmp.getClavePrsupuestal());
                         * 
                         * capitalHumanoRepo.save(plaza);
                         * //empleadoRepository.save(emple);
                         * System.out.println(plaza);
                         * 
                         * NominaMotorCapitalHumanoEntity plazaDB =
                         * capitalHumanoRepo.findByClavePresupuestal(tmp.getClavePrsupuestal());
                         * 
                         * Optional<NominaMotorEmpleadoCapitalHumanoPlazaEntity> relacion
                         * = emplCapitalHumRepo.findByCapitalHumanoIdAndEmpleadoId(plazaDB.getId(),
                         * emple.getIdNumeroEmpleado());
                         * 
                         * if(relacion.isPresent()){
                         * System.out.println("Relacion existente de capital humano empleado:: "+
                         * emple.getIdNumeroEmpleado());
                         * } else {
                         * NominaMotorEmpleadoCapitalHumanoPlazaEntity relacionN = new
                         * NominaMotorEmpleadoCapitalHumanoPlazaEntity();
                         * relacionN.setEmpleadoId(emple.getIdNumeroEmpleado());
                         * relacionN.setCapitalHumanoId(plazaDB.getId());
                         * 
                         * emplCapitalHumRepo.save(relacionN);
                         * }
                         */

                    } else {
                        // write the string to the file
                        // writer.write("Empleado no localizado: ");
                        writer.write(tmp.getRfc() + " " + tmp.getNombre());
                        writer.write("\n");

                    }
                }
            }

            // close the writer
            writer.close();

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        log.info("Termina proceso de actualizacion tipo Nomina Empleado.");

        System.out.println("Total Capital Humano::: " + emplCapitalHumRepo.count());

        return true;
    }

    public Boolean processUpdateTipoNom() {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        int u = 0;
        List<CatEmpleadoBase> datosEmpleados = redfFile.getlistaEmpleados();
        for (CatEmpleadoBase tmp : datosEmpleados) {
            if (tmp.getCURP().length() > 10) {

                List<NominaMotorCatPuestoEntity> listaPuestos = motorNCatPuestoRepository
                        .listarCatPuesto(tmp.getCategoria(), tmp.getClaveFederal(), tmp.getPuesto());

                if (listaPuestos.size() > 0) {
                    for (NominaMotorCatPuestoEntity pustTmp : listaPuestos) {
                        pustTmp.setTipoNomina(tmp.getTipoNomina());
                        motorNCatPuestoRepository.save(pustTmp);
                        u++;
                    }
                }
                // Optional<EmpleadoEntity> tc = empleadoRepository.findByCURP( tmp.getCURP() );
                // if( tc.isPresent() ){
                // EmpleadoEntity emple = tc.get();
                /***
                 * Se elimino el tipo de nomina de empleados
                 *
                 * emple.setTipoNomina(tmp.getTipoNomina());
                 * empleadoRepository.save(emple);
                 */
                // }
            }
        }

        log.info(" datosEmpleados :: " + datosEmpleados.size());
        log.info(" datos actualizados :: " + u);
        log.info("Termina proceso de actualizacion tipo Nomina Empleado.");

        return true;
    }

    public Boolean processUpdateNumEmpleado() {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        List<CatEmpleadoBase> datosEmpleados = redfFile.getlistaEmpleados();
        for (CatEmpleadoBase tmp : datosEmpleados) {
            if (tmp.getCURP().length() > 10) {

                Optional<EmpleadoEntity> tc = empleadoRepository.findByCURP(tmp.getCURP());
                if (tc.isPresent()) {
                    EmpleadoEntity emple = tc.get();
                    emple.setNumeroEmpleado(tmp.getNumeroEmpleado());
                    empleadoRepository.save(emple);
                }
            }
        }
        log.info("Termina proceso de actualizacion numero de empleado.");

        return true;
    }

    public Boolean processDivisionPlazas() {
        ReadFile_Plazas redfFile = new ReadFile_Plazas();

        List<ClavesPuestosDivision> datos = redfFile.getPuestosDividir();

        System.out.println("lsita datso:" + datos.size());
        for (ClavesPuestosDivision tmp : datos) {
            if (!tmp.getCveFed().isEmpty()) {

                List<NominaMotorCatPuestoEntity> listPuestos = motorNCatPuestoRepository
                        .listarCatPuestoByCvFedPuesto(tmp.getCveFed(), tmp.getPuesto());
                System.out.println("listPuestos " + listPuestos.size());
                for (NominaMotorCatPuestoEntity puesto : listPuestos) {
                    List<NominaMotorPlazaEntity> listPlazas = nominaMotorPlazaRepository
                            .listarPlazasByPuesto(puesto.getId());

                    for (NominaMotorPlazaEntity plazTmp : listPlazas) {

                        plazTmp.setDividirPlaza(1); // 0 --> no se divide 1 --> se permite dividir

                        nominaMotorPlazaRepository.save(plazTmp);
                        log.info("se actualiza la plaza " + plazTmp.getPlazaConcat() + " se permite dividir");
                    }
                }
            }
        }
        log.info("Termina proceso de actualizacion.");

        return true;
    }

    public List<TEFiliacionEntity> descriptionTeFiliacionProcess() {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        List<TEFiliacionEntity> datosEmpleados = redfFile.descriptionTeFiliacionProcess();
        for (TEFiliacionEntity tmp : datosEmpleados) {
            if (tmp.getRfc().length() > 10) {

                Optional<TEFiliacionEntity> tc = teFiliacionRepository.findByCurp(tmp.getCurp());
                if (!tc.isPresent()) {
                    teFiliacionRepository.save(tmp);
                }
            }
        }

        return datosEmpleados;
    }

    public List<TEFiliacionEntity> bancoTeFiliacionProcess() {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        List<TEFiliacionEntity> datosEmpleados = redfFile.descriptionTeFiliacionProcess();
        for (TEFiliacionEntity tmp : datosEmpleados) {
            if (tmp.getRfc().length() > 10) {
                Optional<TEFiliacionEntity> tc = teFiliacionRepository.findByCurp(tmp.getCurp());
                if (tc.isPresent()) {
                    System.out.println("Encontrado....!!! ");
                    TEFiliacionEntity db = tc.get();
                    db.setCuentaClabe(tmp.getCuentaClabe());
                    db.setBanco(tmp.getBanco());
                    teFiliacionRepository.save(db);
                }
            }
        }

        return datosEmpleados;
    }

    public List<PersonaEntity> personasProcessToTeFiliacion() {

        List<TEFiliacionEntity> datosEmpleados = teFiliacionRepository.findAll();

        for (TEFiliacionEntity tmp : datosEmpleados) {

            Optional<PersonaEntity> tc = personaRepository.findByRfc(tmp.getRfc());

            if (!tc.isPresent()) {

                PersonaEntity person = new PersonaEntity();
                person.setRfc(tmp.getRfc());
                person.setTipoPersona(TipoPersona.FISICA);
                person.setNombre(tmp.getNombre());
                person.setPrimerApellido(tmp.getPrimerApellido());
                person.setSegundoApellido(tmp.getSegundoApellido());

                personaRepository.save(person);
            }

        }

        return personaRepository.findAll();

    }

    public List<EmpleadoEntity> empleadosProcessFiliacionPersona() {

        List<TEFiliacionEntity> datosEmpleados = teFiliacionRepository.findAll();

        for (TEFiliacionEntity tmp : datosEmpleados) {

            Optional<PersonaEntity> personaTmp = personaRepository.findByRfc(tmp.getRfc());

            if (personaTmp.isPresent()) {

                Optional<EmpleadoEntity> emplTmp = empleadoRepository.findByfiliacionIdAndIdPersona(tmp.getId(),
                        personaTmp.get().getIdPersona());

                if (!emplTmp.isPresent()) {
                    EmpleadoEntity empleado = new EmpleadoEntity();
                    empleado.setCURP(tmp.getCurp());
                    empleado.setEstadoCivilId("1");
                    empleado.setGeneroId(tmp.getGeneroId());
                    empleado.setFiliacionId(tmp.getId());
                    empleado.setPersona(personaTmp.get());
                    empleado.setNivelMaximoDeEstudiosId("1");
                    System.out.println("guardar empleado filiacion:" + tmp.getId() + " persona id "
                            + personaTmp.get().getIdPersona());
                    empleadoRepository.save(empleado);
                }
            }

        }

        return empleadoRepository.findAll();
    }

    public List<MotorNominaCentroTrabajoEntity> poblarCentrosTrabajo() {

        List<TcTccEntity> datosCCT = tcTccRepository.findAll();
        int i = 1;
        for (TcTccEntity tmp : datosCCT) {

            Optional<MotorNominaCentroTrabajoEntity> cctTmp = notorNominaCentroTrabajoRepository
                    .findByClaveCct(tmp.getClaveCct());

            if (!cctTmp.isPresent()) {
                MotorNominaCentroTrabajoEntity centro = new MotorNominaCentroTrabajoEntity();

                centro.setClaveCct(tmp.getClaveCct());
                centro.setCctAlmacen(tmp.getCctAlmace());
                centro.setAlmace(tmp.getAlmace());
                centro.setCctSerreg(tmp.getCctSerreg());
                centro.setSerreg(tmp.getSerreg());
                centro.setCctSector(tmp.getCctSector());
                centro.setSector(tmp.getSector());
                centro.setCctZona(tmp.getCctZona());
                centro.setZonaEscolar(tmp.getZonaEscolar());
                centro.setNombre(tmp.getNombreCt());
                centro.setTipoCctId(1);
                i++;
                notorNominaCentroTrabajoRepository.save(centro);
            }

        }
        System.out.println("Tamaño:::: " + i);

        return notorNominaCentroTrabajoRepository.findAll();
    }

    public List<MotorNominaCentroTrabajoEntity> updateCentrosTrabajo() {

        List<TcTccEntity> datosCCT = tcTccRepository.findAll();
        int i = 1;
        for (TcTccEntity tmp : datosCCT) {

            Optional<MotorNominaCentroTrabajoEntity> cctTmp = notorNominaCentroTrabajoRepository
                    .findByClaveCct(tmp.getClaveCct());

            if (cctTmp.isPresent()) {
                MotorNominaCentroTrabajoEntity centro = cctTmp.get();

                centro.setColonia(tmp.getColonia());
                centro.setLocalidad(tmp.getLocalidad());
                centro.setMunicipio(tmp.getMunicipio());
                centro.setCodPostal(tmp.getCodPostal());
                centro.setEstatus(tmp.getEstatus());

                i++;
                notorNominaCentroTrabajoRepository.save(centro);
            }

        }
        System.out.println("Tamaño:::: " + i);

        return notorNominaCentroTrabajoRepository.findAll();
    }

    public List<NominaMotorEmpladoPlazaEntity> poblarPlazas() {

        ReadFile_Plazas redfFile = new ReadFile_Plazas();
        List<CatEmpleadoBase> listEmp = redfFile.almacenaPlazasPuestosProcess();

        /************************/

        for (CatEmpleadoBase tmp : listEmp) {

            System.out.println("CatPuesto buscar {" + tmp.getCURP() + "}  {" + tmp.getCategoria() + "} {"
                    + tmp.getClaveFederal() + "}" + "{" + tmp.getPuesto() + "}");

            if (!tmp.getClaveFederal().isEmpty() && !(tmp.getPuesto().isEmpty() || tmp.getPuesto().equals("PUESTO"))) {

                Optional<MotorNominaClaveFederalCatEntity> tmpCveFec = motorNomiClaveFederalRepo
                        .findByCvefed(tmp.getClaveFederal());
                if (!tmpCveFec.isPresent()) {
                    MotorNominaClaveFederalCatEntity tmpCveFecT = new MotorNominaClaveFederalCatEntity(
                            tmp.getClaveFederal());
                    motorNomiClaveFederalRepo.save(tmpCveFecT);
                }

                Optional<MotorNominaPuestoCatEntity> tmpPuestoC = puestoRepository.findByName(tmp.getPuesto());
                if (!tmpPuestoC.isPresent()) {
                    MotorNominaPuestoCatEntity tmpPuestoT = new MotorNominaPuestoCatEntity(tmp.getPuesto());
                    puestoRepository.save(tmpPuestoT);
                }

                List<NominaMotorCatPuestoEntity> listPuesto = motorNCatPuestoRepository
                        .listarCatPuesto(tmp.getCategoria(), tmp.getClaveFederal(), tmp.getPuesto());

                if (listPuesto.size() == 0) {
                    System.out.println("CatPuesto ...{" + tmp.getCategoria() + "-" + tmp.getClaveFederal() + "-"
                            + tmp.getPuesto() + "}");

                    if (tmp.getCategoria().isEmpty()) {
                        System.out.println("insertado vacio ");
                        // Optional<MotorNominaCategoriaCatEntity> vacio =
                        // motorNomiCategoryRepo.findByName("");

                        motorNCatPuestoRepository.insertCatPuesto2((554), tmp.getClaveFederal(), tmp.getPuesto());
                    } else {
                        motorNCatPuestoRepository.insertCatPuesto(tmp.getCategoria(), tmp.getClaveFederal(),
                                tmp.getPuesto());
                    }

                } else {
                    System.out.println("CatPuesto existente XXXXXXXX {" + tmp.getCategoria() + "} {"
                            + tmp.getClaveFederal() + "}" + "{" + tmp.getPuesto() + "}");
                }

                listPuesto = motorNCatPuestoRepository.listarCatPuesto(tmp.getCategoria(), tmp.getClaveFederal(),
                        tmp.getPuesto());

                Optional<NominaMotorPlazaEntity> plazaTmp = nominaMotorPlazaRepository
                        .findByPlazaConcat(tmp.getPlaza());

                if (plazaTmp.isPresent()) {
                    System.out.println("Plaza existente...{" + tmp.getPlaza() + "}");

                } else {
                    NominaMotorPlazaEntity tPlaza = new NominaMotorPlazaEntity();
                    tPlaza.setPuesto(listPuesto.get(0)); // .setPuestoId(listPuesto.get(0).getId());
                    // tPlaza.setClaveCct(tmp.getCentroTrabajo());
                    Optional<MotorNominaCentroTrabajoEntity> cctTmp = notorNominaCentroTrabajoRepository
                            .findByClaveCct(tmp.getCentroTrabajo());

                    tPlaza.setCentroTrabajo(cctTmp.get());
                    tPlaza.setClavePresupuestal(tmp.getClavePresupuestal());
                    tPlaza.setConPlaza(tmp.getConPlaza());
                    tPlaza.setHoras(Math.round(Float.parseFloat(tmp.getHoras())));
                    tPlaza.setCategoriaPuesto(tmp.getCategoriPuesto());
                    tPlaza.setSubUnidad(tmp.getSubUnidad());
                    tPlaza.setCodigoPago(tmp.getCodigoPago());
                    tPlaza.setUnidad(tmp.getUnidad());
                    // tPlaza.setModelo("");
                    // tPlaza.setNivel(tmp.getNivel());
                    tPlaza.setPlazaConcat(tmp.getPlaza());
                    System.out.println("*****************************************");
                    System.out.println(tPlaza);

                    nominaMotorPlazaRepository.save(tPlaza);
                    System.out.println("Se almacena :: {" + tmp.getPlaza() + "}");

                }

                plazaTmp = nominaMotorPlazaRepository.findByPlazaConcat(tmp.getPlaza());

                Optional<EmpleadoEntity> empleado = empleadoRepository.findByCURP(tmp.getCURP());

                if (empleado.isPresent()) {
                    // verificamos que exista la relacion empleado plaza para almacenar
                    Optional<List<NominaMotorEmpladoPlazaEntity>> empPlazaTmp = nominaMotorEmpPlazaRepository
                            .findByPlazaIdAndEmpleadoId(plazaTmp.get().getId(), empleado.get().getIdNumeroEmpleado());

                    if (empPlazaTmp.isPresent()) {
                        System.out.println("Relacion empleado plaza existente :: {" + tmp.getPlaza() + "}");
                        System.out.println("*****************************");
                    } else {

                        Optional<MotorNominaCentroTrabajoEntity> cct = notorNominaCentroTrabajoRepository
                                .findByClaveCct(tmp.getCentroTrabajo());

                        NominaMotorEmpladoPlazaEntity empPla = new NominaMotorEmpladoPlazaEntity();
                        empPla.setEmpleadoId(empleado.get().getIdNumeroEmpleado());
                        empPla.setPlazaId(plazaTmp.get().getId());
                        empPla.setCentroTrabajoId(cct.get().getId());
                        nominaMotorEmpPlazaRepository.save(empPla);
                        System.out.println("*****************************");
                    }
                }

            }

            /*************************/
        } // end for
        return nominaMotorEmpPlazaRepository.findAll();

    }

    public Page<DatosPlazaCompletaDTO> getListaPlazas(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<DatosPlazaCompletaDTO> lista = nominaMotorPlazaRepository.getListaPlazas(pageable);
        // lista.getContent();
        for (DatosPlazaCompletaDTO plaza : lista.toList()) {

            DatosCatPuestosDTO puestoDto = motorNCatPuestoRepository.getCatPuestoById(plaza.getPuesto_id());
            DatosPuestosResponse puest = new DatosPuestosResponse();
            if (puestoDto != null) {

                puest.setCatPuestoId(puestoDto.getCatPuestoId());
                puest.setCategoriaId(puestoDto.getCategoriaId());
                puest.setClaveFederalId(puestoDto.getClaveFederalId());
                puest.setPuestoId(puestoDto.getPuestoId());
                puest.setCategoriaName(puestoDto.getCategoriaName());
                puest.setCvefed(puestoDto.getCvefed());
                puest.setPuestoName(puestoDto.getPuestoName());
            }
            plaza.setPuesto(puestoDto);

        }
        return lista;
    }

    public Page<DatosPlazaCompletaProyection> getListaPlazasFiltro(Integer page, Integer size, Integer status) {
        Pageable pageable = PageRequest.of(page, size);
        return nominaMotorPlazaRepository.getListaPlazasFiltro(pageable, status);
    }

    public Page<DTOPlazasLista> plazas(Pageable pageable) {
        return nominaMotorPlazaRepository.findAllBy(pageable);
    }

    public NominaMotorPlazaEntity obtenerDatosPorPlaza(Long id) throws Exception {
        Optional<NominaMotorPlazaEntity> plazaTmp = nominaMotorPlazaRepository.findById(id);
        if (!plazaTmp.isPresent()) {
            return null;
        }
        return plazaTmp.get();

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

    public void procesaTabulador() {

        TabuladorUtilities tabUtils = new TabuladorUtilities(cveFedRepository, puestoRepository, categoryRepository,
                perceptionRepository, tabuladorRepository);

        ReadFile_Tabulador tabulador = new ReadFile_Tabulador(tabUtils);

        tabulador.readFile();

    }

    public void iniciarCargaConceptos() {

        TabuladorUtilities tabUtils = new TabuladorUtilities(cveFedRepository, puestoRepository, categoryRepository,
                perceptionRepository, tabuladorRepository);

        ReadFile_Tabulador tabulador = new ReadFile_Tabulador(tabUtils);

        tabulador.readFileForConcepts();

    }

    /**
     * Procesa un InputStream de Excel (.xls o .xlsx) con el tabulador y lo
     * inserta en base de datos, devolviendo un resumen de resultados.
     */
    public RespuestaCargaTabulador procesarArchivoInterno(InputStream is, Integer tipoTabuladorId) {
        int total = 0;
        int exitosos = 0;
        int errores = 0;
        List<String> detalles = new ArrayList<>();

        // 1) Cargar todos los datos de catálogo en memoria para acelerar búsquedas
        Map<String, MotorNominaClaveFederalCatEntity> cveFedMap = cveFedRepository.findAll().stream()
                .collect(Collectors.toMap(e -> e.getCvefed().trim().toUpperCase(),
                        Function.identity(), (a, b) -> a));
        Map<String, MotorNominaPuestoCatEntity> puestoMap = puestoRepository.findAll().stream()
                .collect(Collectors.toMap(e -> e.getName().trim().toUpperCase(),
                        Function.identity(), (a, b) -> a));
        Map<String, MotorNominaCategoriaCatEntity> catMap = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(e -> e.getName().trim().toUpperCase(),
                        Function.identity(), (a, b) -> a));
        // percepciones “globales” (para lookup y creación)
        Map<String, MotorNominaPercepcionEntity> percepMap = perceptionRepository.findAll().stream()
                .collect(Collectors.toMap(e -> e.getCodigoEstatal().trim().toUpperCase(),
                        Function.identity(), (a, b) -> a));
        Map<String, TipoTabuladorEntity> tipoTabMap = tipoTabuladorRepository.findAll().stream()
                .collect(Collectors.toMap(e -> e.getNombre().trim().toUpperCase(),
                        Function.identity(), (a, b) -> a));

        // Helper: map de índice de columna → PercepciónEntity según encabezado
        Map<Integer, MotorNominaPercepcionEntity> headerPercepMap = new HashMap<>();

        try (Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);

            System.out.println("sheetName: " + sheet.getSheetName());

            int lastRow = sheet.getLastRowNum();

            for (int r = 0; r <= lastRow; r++) {
                Row row = sheet.getRow(r);

                System.out.println("rowNumber: " + r);

                if (row == null) {
                    // opcional: contar fila vacía si es data row
                    continue;
                }

                // == 1) Fila de encabezado: cargamos percepciones por columna ==
                if (r == 0) {
                    int lastCol = row.getLastCellNum();
                    for (int c = 3; c < lastCol; c++) {
                        String codigoEstatal = getCellValue(row.getCell(c)).toUpperCase();
                        if (codigoEstatal.isBlank() || c == 4 || c == 24)
                            continue;

                        // validar/existir o crear nueva percepción
                        MotorNominaPercepcionEntity p = percepMap.computeIfAbsent(
                                codigoEstatal,
                                k -> {
                                    var m = new MotorNominaPercepcionEntity();
                                    m.setDescripcion(k);
                                    return perceptionRepository.save(m);
                                });
                        headerPercepMap.put(c, p);
                    }
                    continue; // no procesar datos en esta fila
                }

                // == 2) Saltar hasta la fila de datos real (r>=4) ==
                if (r < 2) {
                    continue;
                }

                // == 3) Procesar cada fila de datos, insert múltiple por cada columna mapeada
                // ==
                try {
                    // 3.1) Leer y normalizar cveFed / puesto / categoría
                    String cv = getCellValue(row.getCell(0)).toUpperCase();
                    String pu = getCellValue(row.getCell(1)).toUpperCase();
                    String ca;

                    if (row.getCell(2) != null)
                        ca = getCellValue(row.getCell(2)).toUpperCase();
                    else
                        ca = "";

                    if (cv.isBlank() || pu.isBlank()) {
                        throw new IllegalArgumentException("Faltan clave federal, puesto o categoría");
                    }

                    MotorNominaClaveFederalCatEntity cveFed = cveFedMap.computeIfAbsent(cv,
                            k -> cveFedRepository.save(new MotorNominaClaveFederalCatEntity(k)));
                    MotorNominaPuestoCatEntity puesto = puestoMap.computeIfAbsent(pu,
                            k -> puestoRepository.save(new MotorNominaPuestoCatEntity(k)));
                    MotorNominaCategoriaCatEntity categoria = catMap.computeIfAbsent(ca,
                            k -> categoryRepository.save(new MotorNominaCategoriaCatEntity(k)));

                    // 3.2) Tipo de tabulador (viene fijo por fila, celda 4)
                    String tipoNombre = getCellValue(row.getCell(4)).toUpperCase();
                    if (tipoNombre.isBlank()) {
                        throw new IllegalArgumentException("Tipo de tabulador vacío");
                    }

                    TipoTabuladorEntity tipo = new TipoTabuladorEntity();
                    tipo.setId(Long.parseLong(tipoTabuladorId + ""));

                    switch (tipoTabuladorId) {

                        case 1:
                            tipo.setNombre("conPlan");
                            break;
                        case 2:
                            tipo.setNombre("sinPlan");
                            break;
                        case 3:
                            tipo.setNombre("interinos");
                            break;
                        default:
                            tipo.setNombre("");

                    }

                    // 3.3) Por cada columna de header (excepto columna 4), insertar registro
                    for (var entry : headerPercepMap.entrySet()) {
                        int colIndex = entry.getKey();
                        if (colIndex == 4) {
                            // según comentario: excepto columna 4
                            continue;
                        }
                        MotorNominaPercepcionEntity percepHeader = entry.getValue();
                        Double valor = parseDouble(getCellValue(row.getCell(colIndex)));
                        if (valor == null) {
                            // sin valor numérico → no insert
                            continue;
                        }

                        total++; // contamos cada intento de inserción
                        TabuladorPK pk = new TabuladorPK();
                        pk.setCveFedId(cveFed.getId());
                        pk.setPuestoId(puesto.getId());
                        pk.setCategoriaId(categoria.getId());
                        pk.setPercepcionId(percepHeader.getId());
                        pk.setTipoTabuladorId(tipo.getId());

                        Optional<NominaMotorTabuladorBaseConPlan> tab = tabuladorRepository.getTbaulador(
                                categoria.getId(), cveFed.getId(), puesto.getId(), percepHeader.getId(), tipo.getId());

                        if (!tab.isPresent()) {

                            NominaMotorTabuladorBaseConPlan ent = new NominaMotorTabuladorBaseConPlan();
                            ent.setPk(pk);
                            ent.setCveFed(cveFed);
                            ent.setPuesto(puesto);
                            ent.setCategoria(categoria);
                            ent.setPercepcion(percepHeader);
                            ent.setTabulador(tipo);
                            ent.setAmmount(valor);
                            ent.setPuestoConcat(cv + pu + ca);

                            tabuladorRepository.save(ent);

                        }
                        exitosos++;
                    }

                } catch (Exception filaEx) {
                    filaEx.printStackTrace();
                    errores++;
                    detalles.add("Fila " + (r + 1) + ": " + filaEx.getMessage());
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return new RespuestaCargaTabulador(
                    0, 0, 1,
                    List.of("Error general: " + ex.getMessage()));
        }

        // 4) Devolver resumen actualizado por entrada
        return new RespuestaCargaTabulador(total, exitosos, errores, detalles);
    }

    // Métodos auxiliares para leer celdas y parsear
    private String getCellValue(Cell cell) {
        if (cell == null)
            return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case NUMERIC:
                double d = cell.getNumericCellValue();
                return d == Math.floor(d)
                        ? String.valueOf((long) d)
                        : String.valueOf(d);
            case FORMULA:
                return getCellValue(cell.getSheet()
                        .getWorkbook()
                        .getCreationHelper()
                        .createFormulaEvaluator()
                        .evaluateInCell(cell));
            default:
                return "";
        }
    }

    private Integer parseInt(String s) {
        try {
            return (s == null || s.isBlank()) ? null : (int) Math.round(Double.parseDouble(s));
        } catch (Exception e) {
            return null;
        }
    }

    private Double parseDouble(String s) {
        try {
            return (s == null || s.isBlank()) ? null : Double.parseDouble(s);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Crea y guarda un nuevo tipo de tabulador.
     * 
     * public NominaMotorTipoTabuladorEntity crearTipoTabulador(TipoTabuladorRequest
     * req) {
     * NominaMotorTipoTabuladorEntity ent = new NominaMotorTipoTabuladorEntity();
     * ent.setTipoId(req.getTipoId());
     * ent.setNombre(req.getNombre());
     * ent.setDesde(toYyyyMMdd(req.getDesde())); // <-- antes:
     * setDesde(req.getDesde())
     * ent.setHasta(toYyyyMMdd(req.getHasta())); // <-- antes:
     * setHasta(req.getHasta())
     * ent.setIsActivo(req.getIsActivo());
     * ent.setDescripcion(req.getDescripcion());
     * ent.setFechaCarga(LocalDateTime.now());
     * return nominaMotorTipoTabuladorRepository.save(ent);
     * }
     * 
     */

    /**
     * Devuelve todos los tipos de tabulador.
     * 
     * public List<NominaMotorTipoTabuladorEntity> listarTiposTabulador() {
     * return nominaMotorTipoTabuladorRepository.findAll();
     * }
     */
    /**
     * Recupera el tipo de tabulador y todas sus filas de detalle.
     * 
     * @throws EntityNotFoundException si el ID no existe.
     */
    public Map<String, Object> obtenerTipoYDetalle(Integer id) {
        Optional<NominaMotorTipoTabuladorEntity> tipoOpt = nominaMotorTipoTabuladorRepository.findById(id);
        if (tipoOpt.isEmpty()) {
            throw new EntityNotFoundException("Tipo de tabulador no encontrado con id " + id);
        }
        List<NominaMotorTabuladorBaseConPlan> detalles = tabuladorRepository.findByPkTipoTabuladorId(id);

        return Map.of(
                "tipo", tipoOpt.get(),
                "detalles", detalles);
    }

    /**
     * Obtiene todas las filas de tabulador para un tipo de nómina
     * y los datos de ese tipo.
     * 
     * 
     * public Map<String, Object> obtenerPorTipoNomina(Integer tipoNominaId) {
     * 
     * // 1) Recuperar el tipo de nómina
     * NominaMotorTipoTabuladorEntity tipo =
     * nominaMotorTipoTabuladorRepository.findById(tipoNominaId)
     * .orElseThrow(() -> new EntityNotFoundException(
     * "Tipo de nómina no encontrado con id " + tipoNominaId));
     * 
     * // 2) Recuperar los detalles de tabulador
     * List<NominaMotorTabuladorBaseConPlan> detalles =
     * tabuladorRepository.findByTipoNominaId(tipoNominaId);
     * 
     * return Map.of(
     * "tipoNomina", tipo,
     * "detalles", detalles);
     * }
     */

    /**
     * Actualiza un tipo de tabulador existente.
     * 
     * @param id  ID del tipo de tabulador a actualizar.
     * @param req DTO con los nuevos valores.
     * @return La entidad actualizada.
     * @throws EntityNotFoundException si no existe un registro con ese ID.
     */
    @Transactional
    public NominaMotorTipoTabuladorEntity actualizarTipoTabulador(
            Integer id,
            TipoTabuladorRequest req) {

        NominaMotorTipoTabuladorEntity entidad = nominaMotorTipoTabuladorRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Tipo de tabulador no encontrado con id " + id));

        entidad.setTipoId(req.getTipoId());
        entidad.setNombre(req.getNombre());
        entidad.setDesde(toYyyyMMdd(req.getDesde()));
        entidad.setHasta(toYyyyMMdd(req.getHasta()));
        entidad.setIsActivo(req.getIsActivo());
        entidad.setDescripcion(req.getDescripcion());
        entidad.setFechaCarga(LocalDateTime.now());

        return nominaMotorTipoTabuladorRepository.save(entidad);
    }

    /**
     * Elimina un tipo de tabulador existente.
     * 
     * @param id ID del tipo de tabulador a eliminar.
     * @throws EntityNotFoundException si no existe un registro con ese ID.
     */
    @Transactional
    public void eliminarTipoTabulador(Integer id) {
        NominaMotorTipoTabuladorEntity entidad = nominaMotorTipoTabuladorRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Tipo de tabulador no encontrado con id " + id));
        nominaMotorTipoTabuladorRepository.delete(entidad);
    }

    /**
     * Elimina un registro de tabulador por su ID.
     * 
     * @param id ID del registro a eliminar.
     * @throws EntityNotFoundException si no existe.
     */
    @Transactional
    public void eliminarRegistroTabulador(Integer id) {
        var entidad = tabuladorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Registro de tabulador no encontrado con id " + id));
        tabuladorRepository.delete(entidad);
    }

    @Transactional
    public void updateAmmount(Integer id, Double ammount) {
        if (ammount == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ammount es requerido");
        }
        int updated = tabuladorRepository.updateAmmountById(id, ammount);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado: id=" + id);
        }
    }

    /*
     * public RespuestaCargaTabulador procesarArchivoInterno(InputStream is, Integer
     * tipoTabuladorId) {
     * return procesarArchivoInterno(is, tipoTabuladorId);
     * }
     */

    private Integer toYyyyMMdd(LocalDate d) {
        if (d == null)
            return null;
        return d.getYear() * 10000 + d.getMonthValue() * 100 + d.getDayOfMonth();
    }


     public Boolean updateProyProgram( ) {

        try{
            int page = 0 ;
            int size = 100;
            
                
            for( int i = 0; i < 70; i++){
                System.out.println("************ pagina  :" + i + " size : "+size);        
                Pageable pageable = PageRequest.of(i, size);
                Page<NominaMotorPlazaEntity> pagina = nominaMotorPlazaRepository.findByPage(pageable);

                Iterator<NominaMotorPlazaEntity> iterator = pagina.getContent().iterator();

                while( iterator.hasNext() ){
                    NominaMotorPlazaEntity plaz = iterator.next();

                    if(plaz.getActividad() == null){
                        Integer idClvFed = plaz.getPuesto().getClaveFederalId();
                        MotorNominaClaveFederalCatEntity clvFed = cveFedRepository.getById( (long) idClvFed );
                        MotorNominaCentroTrabajoEntity  centroCt =  plaz.getCentroTrabajo();
                        MotorNominaPuestoCatEntity  puesto = puestoRepository.getById( (long) plaz.getPuesto().getPuestoId() );

                        // FISICA
                        if(clvFed != null && clvFed.getCvefed().equals("E07")) {
                                    //SET SUBPROGRAM = 3,   PROY = 32,  COMPONENTE = 3,  ACTIVIDAD = 12,   UNID = 1003
                                    plaz.setSubPrograma("3");
                                    plaz.setProyecto("32");
                                    plaz.setComponente("3");
                                    plaz.setActividad("12");
                                    plaz.setUnid("1003");
                                    nominaMotorPlazaRepository.save(plaz);
                        }

                       if(centroCt != null && centroCt.getClaveCct().contains("FZF")){
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("32");
                            plaz.setComponente("3");
                            plaz.setActividad("12");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                       }

                       // BIBLIOTECAS
                       //REPLA SUBPROGRAM WITH 3, PROY WITH 34, COMPONENTE WITH 3, ACTIVIDAD WITH 27,UNID WITH 1002 FOR 
                       //'BIBL'$PUESTO OR '2TEC ESP'$PUESTO OR '2ESP. TECNICO'$PUESTO 
                       if(puesto.getName().contains("BIBL") || puesto.getName().contains("2TEC ESP") || puesto.getName().contains("2ESP. TECNICO")){
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("34");
                            plaz.setComponente("3");
                            plaz.setActividad("27");
                            plaz.setUnid("1002");
                            nominaMotorPlazaRepository.save(plaz);
                       }
                       //REPLA SUBPROGRAM WITH 3, PROY WITH 34, COMPONENTE WITH 3, ACTIVIDAD WITH 27,UNID WITH 1002 FOR PROY=0 AND 'BBI'$CCT
                       if(plaz.getProyecto().equals("0") && centroCt != null && centroCt.getClaveCct().contains("BBI")){
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("34");
                            plaz.setComponente("3");
                            plaz.setActividad("27");
                            plaz.setUnid("1002");
                            nominaMotorPlazaRepository.save(plaz);
                       }

                       //SUPERIOR SEMIESCOLARIZADO
                       //REPLA SUBPROGRAM WITH 0, PROY WITH 3, COMPONENTE WITH 1, ACTIVIDAD WITH 1 FOR UPPER(TIPOS)='M'
                        if( centroCt != null && centroCt.getTipoCctId() == 9){
                            plaz.setSubPrograma("0");
                            plaz.setProyecto("3");
                            plaz.setComponente("1");
                            plaz.setActividad("1");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //SECUNDARIA 
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 32, COMPONENTE WITH 2, ACTIVIDAD WITH 10,UNID WITH 1003 FOR MODELO='T' OR CVEFED='E03' OR CVEFED='E04' OR CVEFED='E23'
                        if( (centroCt != null && centroCt.getTipoCctId() == 4) || clvFed.getCvefed().equals("E03") || clvFed.getCvefed().equals("E04") 
                                || clvFed.getCvefed().equals("E23")   ){
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("32");
                            plaz.setComponente("2");
                            plaz.setActividad("10");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 32, COMPONENTE WITH 2, ACTIVIDAD WITH 10,UNID WITH 1003 FOR PROY=0 AND UPPER(TIPOS)='T'
                        if(plaz.getProyecto().equals("0") &&  (centroCt != null && centroCt.getTipoCctId() == 4)){
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("32");
                            plaz.setComponente("2");
                            plaz.setActividad("10");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 32, COMPONENTE WITH 2, ACTIVIDAD WITH 10,UNID WITH 1003 FOR PROY=0 AND SUBSTR(PUESTO,1,1)='S'
                        if(plaz.getProyecto().equals("0") &&  (centroCt != null && centroCt.getTipoCctId() == 6)){
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("32");
                            plaz.setComponente("2");
                            plaz.setActividad("10");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 32, COMPONENTE WITH 2, ACTIVIDAD WITH 10,UNID WITH 1003 FOR PROY=0 AND SUBSTR(PUESTO,1,1)='T'
                        //replazo ya aplicado previamente

                        //REPLA SUBPROGRAM WITH 3, PROY WITH 32, COMPONENTE WITH 2, ACTIVIDAD WITH 10,UNID WITH 1003 FOR PROY=0 AND
                        // ('EES'$CCT OR 'EST'$CCT OR 'ETV'$CCT OR 'FTV'$CCT OR 'AIS'$CCT OR 'FIS'$CCT OR 'DES'$CCT OR 'DST'$CCT OR 'FZT'$CCT)
                        if(plaz.getProyecto().equals("0") &&  (centroCt != null && (centroCt.getClaveCct().contains("EES") || centroCt.getClaveCct().contains("EST")
                            || centroCt.getClaveCct().contains("ETV") || centroCt.getClaveCct().contains("FTV") || centroCt.getClaveCct().contains("AIS") 
                            || centroCt.getClaveCct().contains("FIS") || centroCt.getClaveCct().contains("DES") || centroCt.getClaveCct().contains("DST")
                            || centroCt.getClaveCct().contains("FZT") ) ) ){
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("32");
                            plaz.setComponente("2");
                            plaz.setActividad("10");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                        //INICIAL
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 31, COMPONENTE WITH 1, ACTIVIDAD WITH 2,UNID WITH 1003 FOR UPPER(TIPOS)='C'
                        if( centroCt != null && centroCt.getTipoCctId() == 2 ){
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("31");
                            plaz.setComponente("1");
                            plaz.setActividad("2");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                        //REPLA SUBPROGRAM WITH 3, PROY WITH 31, COMPONENTE WITH 1, ACTIVIDAD WITH 2,UNID WITH 1003 FOR PROY=0 AND ('EDI'$CCT OR 'FCJ'$CCT OR 'DDI'$CCT)
                        if(plaz.getProyecto().equals("0") &&  ( centroCt != null && (centroCt.getClaveCct().contains("EDI") || centroCt.getClaveCct().contains("FCJ")
                            || centroCt.getClaveCct().contains("DDI") ) ) ) {
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("31");
                            plaz.setComponente("1");
                            plaz.setActividad("2");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                        //PREESCOLAR
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 31, COMPONENTE WITH 3, ACTIVIDAD WITH 5,UNID WITH 1003 FOR CVEFED='E02' AND ('EJN'$CCT OR 'DJN'$CCT OR 'FZP'$CCT OR 'FJZ'$CCT)
                        if( clvFed.getCvefed().equals("E02") &&  ( centroCt != null && (centroCt.getClaveCct().contains("EJN") || centroCt.getClaveCct().contains("DJN") 
                            || centroCt.getClaveCct().contains("FZP") || centroCt.getClaveCct().contains("FJZ") ) ) ) {
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("31");
                            plaz.setComponente("3");
                            plaz.setActividad("5");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 31, COMPONENTE WITH 3, ACTIVIDAD WITH 5,UNID WITH 1003 FOR (PROY=0 AND PLAZA='A') AND ('EJN'$CCT OR 'DJN'$CCT OR 'FZP'$CCT OR 'FJZ'$CCT)
                        if(plaz.getProyecto().equals("0") &&  ( centroCt != null && (centroCt.getClaveCct().contains("EJN") || centroCt.getClaveCct().contains("DJN")
                            || centroCt.getClaveCct().contains("FZP") || centroCt.getClaveCct().contains("FJZ") ) ) ) {
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("31");
                            plaz.setComponente("3");
                            plaz.setActividad("5");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                        //REPLA SUBPROGRAM WITH 3, PROY WITH 31, COMPONENTE WITH 3, ACTIVIDAD WITH 5,UNID WITH 1003 FOR PROY=0 AND ('EJN'$CCT OR 'DJN'$CCT OR 'FZP'$CCT OR 'FJZ'$CCT)
                        if(plaz.getProyecto().equals("0") &&  ( centroCt != null && (centroCt.getClaveCct().contains("EJN") || centroCt.getClaveCct().contains("DJN")
                            || centroCt.getClaveCct().contains("FZP") || centroCt.getClaveCct().contains("FJZ") ) ) ) {
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("31");
                            plaz.setComponente("3");
                            plaz.setActividad("5");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                        //PRIMARIA
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 32, COMPONENTE WITH 1, ACTIVIDAD WITH 8,UNID WITH 1003 FOR CVEFED='E02' AND ('EPR'$CCT OR 'DPR'$CCT OR 'FIZ'$CCT OR 'FJS'$CCT)
                        if( clvFed.getCvefed().equals("E02") &&  ( centroCt != null && (centroCt.getClaveCct().contains("EPR") || centroCt.getClaveCct().contains("DPR") 
                            || centroCt.getClaveCct().contains("FIZ") || centroCt.getClaveCct().contains("FJS") ) ) ) {
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("32");
                            plaz.setComponente("1");
                            plaz.setActividad("8");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 32, COMPONENTE WITH 1, ACTIVIDAD WITH 8,UNID WITH 1003 FOR (PROY=0 AND PLAZA='A') AND ('EPR'$CCT OR 'DPR'$CCT OR 'FIZ'$CCT OR 'FJS'$CCT)
                        if(plaz.getProyecto().equals("0") &&  ( centroCt != null && (centroCt.getClaveCct().contains("EPR") || centroCt.getClaveCct().contains("DPR")
                            || centroCt.getClaveCct().contains("FIZ") || centroCt.getClaveCct().contains("FJS") ) ) ) {
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("32");
                            plaz.setComponente("1");
                            plaz.setActividad("8");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 32, COMPONENTE WITH 1, ACTIVIDAD WITH 8,UNID WITH 1003 FOR PROY=0 AND ('EPR'$CCT OR 'DPR'$CCT OR 'FIZ'$CCT 
                        //OR 'FJS'$CCT OR 'FUE'$CCT OR 'FMP'$CCT OR 'FMB'$CCT OR 'DNM'$CCT OR 'TAR'$CCT OR 'DZC'$CCT)
                        if(plaz.getProyecto().equals("0") &&  ( centroCt != null && (centroCt.getClaveCct().contains("EPR") || centroCt.getClaveCct().contains("DPR")
                            || centroCt.getClaveCct().contains("FIZ") || centroCt.getClaveCct().contains("FJS") || centroCt.getClaveCct().contains("FUE") 
                            || centroCt.getClaveCct().contains("FMP") || centroCt.getClaveCct().contains("FMB") || centroCt.getClaveCct().contains("DNM") 
                            || centroCt.getClaveCct().contains("TAR") || centroCt.getClaveCct().contains("DZC") ) ) ) {
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("32");
                            plaz.setComponente("1");
                            plaz.setActividad("8");
                            plaz.setUnid("1003");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                        //CENTROS DE CAPACITACION
                        //REPLA SUBPROGRAM WITH 5, PROY WITH 38, COMPONENTE WITH 1, ACTIVIDAD WITH 48,UNID WITH 1004 FOR 'EBT'$CCT
                        if( centroCt != null && (centroCt.getClaveCct().contains("EBT") ) ) {
                            plaz.setSubPrograma("5");
                            plaz.setProyecto("38");
                            plaz.setComponente("1");
                            plaz.setActividad("48");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 5, PROY WITH 38, COMPONENTE WITH 1, ACTIVIDAD WITH 48,UNID WITH 1004 FOR 'DBT'$CCT OR 'DLT'$CCT OR 'DBA'$CCT
                        if( centroCt != null && (centroCt.getClaveCct().contains("DBT") || centroCt.getClaveCct().contains("DLT") || centroCt.getClaveCct().contains("DBA") ) ) {
                            plaz.setSubPrograma("5");
                            plaz.setProyecto("38");
                            plaz.setComponente("1");
                            plaz.setActividad("48");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 5, PROY WITH 38, COMPONENTE WITH 1, ACTIVIDAD WITH 48,UNID WITH 1004 FOR 'ACC'$CCT
                        if( centroCt != null && (centroCt.getClaveCct().contains("ACC") ) ) {
                            plaz.setSubPrograma("5");
                            plaz.setProyecto("38");
                            plaz.setComponente("1");
                            plaz.setActividad("48");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //ADMINISTRACION DE SERVICIOS EDUCATIVOS
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 43, COMPONENTE WITH 1, ACTIVIDAD WITH 100,UNID WITH 1006 FOR 'ADG'$CCT OR 'AGD'$CCT OR 'AGS'$CCT OR 'EAH'$CCT OR 'FSR'$CCT OR 'ADH'$CCT OR 'FUA'$CCT
                        if( centroCt != null && (centroCt.getClaveCct().contains("ADG") || centroCt.getClaveCct().contains("AGD") || centroCt.getClaveCct().contains("AGS") 
                            || centroCt.getClaveCct().contains("EAH") || centroCt.getClaveCct().contains("FSR") || centroCt.getClaveCct().contains("ADH") 
                            || centroCt.getClaveCct().contains("FUA") ) ) {
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("43");
                            plaz.setComponente("1");
                            plaz.setActividad("100");
                            plaz.setUnid("1006");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                        //MEDIA SUPERIOR
                        //REPLA SUBPROGRAM WITH 5, PROY WITH 38, COMPONENTE WITH 1, ACTIVIDAD WITH 49,UNID WITH 1004 FOR PROY=0 AND 'TEC DOC ASOC'$PUESTO OR 'TEC DOCENTE ASOC'$PUESTO
                        if(plaz.getProyecto().equals("0") && ( puesto.getName().contains("TEC DOC ASOC")  || puesto.getName().contains("TEC DOCENTE ASOC")) ){
                            plaz.setSubPrograma("5");
                            plaz.setProyecto("38");
                            plaz.setComponente("1");
                            plaz.setActividad("49");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                         }
                        //REPLA SUBPROGRAM WITH 5, PROY WITH 38, COMPONENTE WITH 1, ACTIVIDAD WITH 49,UNID WITH 1004 FOR UPPER(TIPOS)='P'
                        if( centroCt != null && centroCt.getTipoCctId() == 5 ){
                            plaz.setSubPrograma("5");
                            plaz.setProyecto("38");
                            plaz.setComponente("1");
                            plaz.setActividad("49");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 5, PROY WITH 38, COMPONENTE WITH 1, ACTIVIDAD WITH 49,UNID WITH 1004 FOR PROY=0 AND ('EBH'$CCT OR 'ETK'$CCT)
                        if(plaz.getProyecto().equals("0") && ( centroCt.getClaveCct().contains("EBH") || centroCt.getClaveCct().contains("ETK")  ) ){
                            plaz.setSubPrograma("5");
                            plaz.setProyecto("38");
                            plaz.setComponente("1");
                            plaz.setActividad("49");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                        //SUPERIOR
                        //REPLA SUBPROGRAM WITH 4, PROY WITH 39, COMPONENTE WITH 1, ACTIVIDAD WITH 59,UNID WITH 1004 FOR CVEFED='E90'
                        if(clvFed != null && clvFed.getCvefed().equals("E90")) {
                            plaz.setSubPrograma("4");
                            plaz.setProyecto("39");
                            plaz.setComponente("1");
                            plaz.setActividad("59");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 4, PROY WITH 39, COMPONENTE WITH 1, ACTIVIDAD WITH 59,UNID WITH 1004 FOR UPPER(TIPOS)='N'
                        if( centroCt != null && centroCt.getTipoCctId() == 5 ){
                            plaz.setSubPrograma("4");
                            plaz.setProyecto("39");
                            plaz.setComponente("1");
                            plaz.setActividad("59");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 4, PROY WITH 39, COMPONENTE WITH 1, ACTIVIDAD WITH 59,UNID WITH 1004 FOR PROY=0 AND SUBSTR(PUESTO,1,1)='N'
                        if(plaz.getProyecto().equals("0") && ( puesto.getName().startsWith("N") ) ){
                            plaz.setSubPrograma("4");
                            plaz.setProyecto("39");
                            plaz.setComponente("1");
                            plaz.setActividad("59");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 4, PROY WITH 39, COMPONENTE WITH 1, ACTIVIDAD WITH 59,UNID WITH 1004 FOR (PROY=0 AND PLAZA='A') 
                        //AND ('EBP'$CCT OR 'ENL'$CCT OR 'DNL'$CCT OR 'DUP'$CCT)
                         if(plaz.getProyecto().equals("0") && ( centroCt.getClaveCct().contains("EBP") || centroCt.getClaveCct().contains("ENL")
                            || centroCt.getClaveCct().contains("DNL") || centroCt.getClaveCct().contains("DUP")  ) ) {
                            plaz.setSubPrograma("4");
                            plaz.setProyecto("39");
                            plaz.setComponente("1");
                            plaz.setActividad("59");
                            plaz.setUnid("1004");
                            nominaMotorPlazaRepository.save(plaz);
                        }
                        //REPLA SUBPROGRAM WITH 4, PROY WITH 39, COMPONENTE WITH 1, ACTIVIDAD WITH 59,UNID WITH 1004 FOR (PROY=0 AND PLAZA='D')
                        // AND ('EBP'$CCT OR 'ENL'$CCT OR 'DNL'$CCT OR 'DUP'$CCT)

                        //EDUCACION ESPECIAL
                        //REPLA SUBPROGRAM WITH 6, PROY WITH 33, COMPONENTE WITH 1, ACTIVIDAD WITH 13,UNID WITH 1002 FOR PROY=0 AND ('DML'$CCT OR 'FSE'$CCT)
                        if(plaz.getProyecto().equals("0") && ( centroCt.getClaveCct().contains("DML") || centroCt.getClaveCct().contains("FSE") ) ){
                            plaz.setSubPrograma("6");
                            plaz.setProyecto("33");
                            plaz.setComponente("1");
                            plaz.setActividad("13");
                            plaz.setUnid("1002");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                        if(centroCt != null && centroCt.getClaveCct().contains("ESU")  ){
                            plaz.setProyecto("41");
                             nominaMotorPlazaRepository.save(plaz);
                        }

                        if(centroCt != null && centroCt.getClaveCct().contains("ENL")  ){
                            plaz.setProyecto("42");
                             nominaMotorPlazaRepository.save(plaz);
                        }

                        //JUBILADOS Y HOMOLOGADOS CENTRALIZADOS
                        //REPLA SUBPROGRAM WITH 3, PROY WITH 43, COMPONENTE WITH 1, ACTIVIDAD WITH 100,UNID WITH 1006 FOR PROY = 0 AND ("HOMO"$PUESTO OR "JUBI"$PUESTO)
                        if(plaz.getProyecto().equals("0")  && ( puesto.getName().contains("HOMO")  || puesto.getName().contains("JUBI")) ){
                            plaz.setSubPrograma("3");
                            plaz.setProyecto("43");
                            plaz.setComponente("1");
                            plaz.setActividad("100");
                            plaz.setUnid("1006");
                            nominaMotorPlazaRepository.save(plaz);
                        }

                    }
                }
            } // end for paginas

            // BROWSE FOR PROY = 0 AND COMPONENTE=0 AND ACTIVIDAD=0
            //falta mostrar los registros q tiene valor cero en estos campos

        } catch(Exception ex){
            System.out.println(ex);
        }
        return true;
     }

    public Boolean updateProyProgram(String id) {
        ReadFile_Empleados redfFile = new ReadFile_Empleados();

        int u = 0;
        List<CatEmpleadoBase> datosEmpleados = redfFile.getEmpleadosBuroFile(id);

        try {

            System.out.println("datosEmpleados size :" + datosEmpleados.size());

            int repetido = 0;
            for (CatEmpleadoBase tmp : datosEmpleados) {

                List<NominaMotorCatPuestoEntity> listPuesto = motorNCatPuestoRepository
                        .listarCatPuesto(tmp.getCategoria(), tmp.getClaveFederal(), tmp.getPuesto());
                System.out.println("lista CatPuesto ...{" + tmp.getCategoria() + "-" + tmp.getClaveFederal() + "-"
                        + tmp.getPuesto() + "} size ::: "+ listPuesto.size() );
                // for(NominaMotorCatPuestoEntity puestoCt: listPuesto){
                // }

                // ************************************************

                List<EmpleadoEntity> listEmpleados = empleadoRepository.findAllByNumeroEmpleado(tmp.getNumeroEmpleado().replace(".0", "").trim());

                System.out.println("getNumeroEmpleado:" + tmp.getNumeroEmpleado().replace(".0", "") );
                
                if (listEmpleados.size() > 0 ) {

                    for(EmpleadoEntity empleado: listEmpleados){

                    for (NominaMotorCatPuestoEntity puesto : listPuesto) {
                        // NominaMotorCatPuestoEntity puesto = listPuesto.get(0);

                        // verificamos que exista la relacion empleado plaza para almacenar
                        List<NominaMotorEmpladoPlazaEntity> empPlazaTmp = nominaMotorEmpPlazaRepository
                                .findAllByEmpleadoId(empleado.getIdNumeroEmpleado());

                        for (NominaMotorEmpladoPlazaEntity tmpEmpPlz : empPlazaTmp) {
                            Optional<NominaMotorPlazaEntity> tmpPlz = nominaMotorPlazaRepository
                                    .findById(tmpEmpPlz.getId());

                            if (tmpPlz.isPresent()) {
                                NominaMotorPlazaEntity plaza = tmpPlz.get();
                                System.out.println(plaza.getPuesto().getId() + "== " + puesto.getId() + " :: ");
                                if (plaza.getPuesto().getId() == puesto.getId()) {
                                    System.out.println(plaza.getPuesto().getId() == puesto.getId());
                                    // encontramos la plaza correcta
                                    System.out.println("plaza localizada: " + plaza.getId());
                                    // if(tmp.getClaveFederal().equals("E07")){
                                    plaza.setProyecto(tmp.getProyecto().replace(".0", ""));
                                    plaza.setObjetivo(tmp.getObjetivo().replace(".0", ""));
                                    plaza.setPrograma(tmp.getPrograma().replace(".0", ""));
                                    plaza.setSubPrograma(tmp.getSubPrograma().replace(".0", ""));
                                    plaza.setComponente(tmp.getComponente().replace(".0", ""));
                                    plaza.setActividad(tmp.getActividad().replace(".0", ""));
                                    plaza.setUnid(tmp.getUnid().replace(".0", ""));

                                    nominaMotorPlazaRepository.save(plaza);
                                    // }
                                }
                            }
                        }
                    }
                }
                }

            } // end for
            System.out.println("Size repetido: " + repetido);

        } catch (Exception e) {
            log.error("Error al procesar el  archivo: {}", e.getMessage(), e);
        }
        return true;
    }

}

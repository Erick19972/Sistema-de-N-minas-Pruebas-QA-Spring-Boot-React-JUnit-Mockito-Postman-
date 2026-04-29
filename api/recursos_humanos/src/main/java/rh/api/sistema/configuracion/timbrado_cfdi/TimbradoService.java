package rh.api.sistema.configuracion.timbrado_cfdi;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import java.nio.charset.StandardCharsets;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Row;
import org.jdom.JDOMException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;

import lombok.extern.slf4j.Slf4j;
import rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans.*;
import rh.api.mapeo_sellado.sellado.cfdi40.exception.CfdiException;
import rh.api.mapeo_sellado.sellado.cfdi40.util.*;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.FiltrosBusquedaRequest;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesConceptosDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorTotalesService;
import rh.api.timbrado.exceptions.ServicesException;
import rh.api.timbrado.services.authentication.Authentication;
import rh.api.timbrado.services.authentication.responses.AuthenticationResponse;
import rh.api.timbrado.services.stamp.Stamp;
import rh.api.timbrado.services.stamp.responses.StampResponseV1;
import rh.core.persistence.model.CfdiEmisoresEntity;
import rh.core.persistence.model.CfdiSeriesEntity;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.MotorNominaCentroTrabajoEntity;
import rh.core.persistence.model.NominaBancosEntity;
import rh.core.persistence.model.TEFiliacionEntity;
import rh.core.persistence.model.TipoCatalogoMunicipiosEntity;
import rh.core.persistence.model.ParametrosFiscalesEntity;
import rh.core.persistence.repository.CfdiEmisoresRepository;
import rh.core.persistence.repository.CfdiSeriesRepository;
import rh.core.persistence.repository.EmpleadoRepository;
import rh.core.persistence.repository.MotorNominaCentroTrabajoRepository;
import rh.core.persistence.repository.NominaBancosRepository;
import rh.core.persistence.repository.ParametrosFiscalesRepository;
import rh.core.persistence.repository.TEFiliacionRepository;
import rh.core.persistence.repository.TipoCatalogoMunicipiosRepository;

import org.jdom.Document;
import org.jdom.Element;

@Service
@Slf4j
public class TimbradoService {

    private static Logger log = (Logger) LogManager.getLogger("TimbradoService");

    @Autowired
    private NominaMotorTotalesService nominaMotorTotalesService;

    @Autowired
    private CfdiSeriesRepository seriesRepo;

    @Autowired
    private CfdiEmisoresRepository emisoresRepo;

    @Autowired
    private ParametrosFiscalesRepository paramFiscalesRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private TEFiliacionRepository teFiliacionRepository;

    @Autowired
    private NominaBancosRepository nomBancosRepository;

    @Autowired
    private TipoCatalogoMunicipiosRepository tipoCatMunicipiosRepo;

    @Autowired
    private MotorNominaCentroTrabajoRepository cctRepository;

    @Value("${nomina.ruta-base}")
    private String BASE_STORAGE_PATH;

    public String pruebaTimbradoLocal() {

        System.out.println("Hello TimbradoService!!! \n");

        String xmlSellado = null;

        try {
            String pat = "cfdv40"; // tfd11";

            String xmlContent = FileUtils.readFileToString(
                    new File("D:\\Proyectos_NetBeans\\Actualizacion_Java21_Emision\\SelladorV21\\SelladorCFDIv21\\CFD_EKU9003173C9_CPI_1674.xml"),                   StandardCharsets.UTF_8);

            getNoCertificado("D:/CFDConnect/CSD/EKU90/EKU9003173C9.cer.pem");

            // System.out.println("XML \n "+ xmlContent);
            System.out.println(":::: \n ");
            CadenaSelloUtils csu = CadenaSelloUtils.getInstance("cfdv40",
                    "D:/CFDConnect/CSD/EKU90/EKU9003173C9.cer.pem",
                    "D:/CFDConnect/CSD/EKU90/EKU9003173C9.key.pem", "30001000000500003416");

            String certificado = csu.getEncripcion().getCertificadoBase64();
            System.out.println("Cadena certificado: " + certificado);

            String noCertificado = csu.getEncripcion().getCertSerie();
            System.out.println("Cadena noCertificado: " + noCertificado);

            xmlSellado = firmarDocumentoXML(xmlContent, certificado, noCertificado, csu);

            log.info(xmlSellado);
            log.info("################################################");

            // Create a Gson instance
            Gson gson = new Gson();
            try {
                Authentication auth = new Authentication("https://services.test.sw.com.mx", "erick.flores@tellso.com" + //
                        "", "yeP$#AV25MDy", null, 0);

                AuthenticationResponse res = auth.authenticate();

                String jsonString = gson.toJson(res);

                log.info(jsonString);

                String token = res.getData().getToken();

                Stamp stamp = new Stamp("https://services.test.sw.com.mx", token, null, 0);

                StampResponseV1 response = stamp.timbrarV1(xmlSellado, false);

                String jsonRespuesta = gson.toJson(response);

                log.info(jsonRespuesta);

            } catch (ServicesException e) {
                log.error(e);
                e.printStackTrace();
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }

        return xmlSellado;
    }

    public String generaCFDI(FiltrosBusquedaRequest filtros, Pageable pageable) {
        Page<NominaMotorTotalesDTO> resultado = nominaMotorTotalesService.buscarPorFiltros(filtros, pageable);

            generaLayOut(resultado);
        return "Proceso Completado";
    }

    public String firmarDocumentoXML(String xmlContent, String certificado, String noCertificado,
            CadenaSelloUtils csu) {
        String xmlProcesado = null;

        try {
            Document doc = JDOMUtil.stringToDocument(xmlContent);

            Element root = doc.getRootElement();

            root.setAttribute("Certificado", certificado.replace("\n", "").replace("\t", "")
                    .replace("\r", "").replace("&#xD", "")); // .replace("#xA;|#xD;", "").
            root.setAttribute("NoCertificado", noCertificado);

            xmlContent = JDOMUtil.documentToString(doc);

            String cadenaOriginal = csu.generarCadenaOriginal(xmlContent);
            System.out.println(cadenaOriginal);

            String base64 = csu.generarFirmaBase64UsandoCadenaExistente(cadenaOriginal);
            System.out.println("Cadena Base64: " + base64);

            root.setAttribute("Sello", base64);

            xmlProcesado = JDOMUtil.documentToString(doc);

        } catch (Exception ex) {
            throw new CfdiException("Error al firmar el documento", ex);
        }

        return xmlProcesado;
    }

    public String getNoCertificado(String path) {
        String cadena = null;
        try {
            FileInputStream fileInputStream = new FileInputStream(path); // Reemplaza con la ruta correcta
            CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
            X509Certificate certificate = (X509Certificate) certificateFactory.generateCertificate(fileInputStream);
            fileInputStream.close();

            // Obtener el número de serie
            BigInteger serialNumber = certificate.getSerialNumber();
            System.out.println("Número de serie: " + serialNumber.toString());
            cadena = serialNumber.toString();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cadena;
    }

    private Comprobante generaComprobante(Page<NominaMotorTotalesDTO> resultado) {
        Comprobante comprobante = new Comprobante();
        try {

            Optional<CfdiEmisoresEntity> emisorT = emisoresRepo.findTopByActivo(true);
            if (!emisorT.isPresent()) {
                throw new CfdiException("El Emisor activo no esta correctamente configurado.");
            }

            CfdiEmisoresEntity emisor = emisorT.get();

            // Iniciamos con los datos de la cabecera del CFDI
            NamespaceXML pn = new NamespaceXML("cfdi", "http://www.sat.gob.mx/cfd/4",
                    "http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd");
            NamespaceXML nomi12 = new NamespaceXML("nomina12", "http://www.sat.gob.mx/nomina12",
                    "http://www.sat.gob.mx/nomina12 http://www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xsd");
            List<NamespaceXML> lln = new ArrayList<NamespaceXML>();
            lln.add(pn);
            lln.add(nomi12);

            comprobante.setNamespacesXML(lln);

            Optional<ParametrosFiscalesEntity> paramFis = paramFiscalesRepository.findByNombre("versionCfdi");
            if(!paramFis.isPresent()){
                throw new CfdiException("La Version del CFDI no esta correctamente configurada.");
            }
            // agregar una funcion de validacion de datos fiscales configurados

            comprobante.setVersion(paramFis.get().getValor_parametro());      // 4.0 

            paramFis = paramFiscalesRepository.findByNombre("exportacionCfdi");
            comprobante.setExportacion(paramFis.get().getValor_parametro());  // 01

           Optional<CfdiSeriesEntity> serieT =seriesRepo.findByIdEmisor(emisor.getId());
           if (!serieT.isPresent()) {
                throw new CfdiException("La Serie del Emisor no esta correctamente configurada.");
            }

            CfdiSeriesEntity serie = serieT.get();


            comprobante.setSerie(serie.getSerie());
            comprobante.setFolio(serie.getFolioActual());
            
            GregorianCalendar gregorianCalendar = new GregorianCalendar();
            gregorianCalendar.setTime(new Date());
            XMLGregorianCalendar xmlgregorianCalendar = DatatypeFactory.newInstance().newXMLGregorianCalendar(gregorianCalendar);
            comprobante.setFecha(xmlgregorianCalendar);

            paramFis = paramFiscalesRepository.findByNombre("formaPagoCfdi");
            comprobante.setFormaPago(paramFis.get().getValor_parametro()); // 01 

            paramFis = paramFiscalesRepository.findByNombre("metodoPagoCfdi");
            comprobante.setMetodoPago(paramFis.get().getValor_parametro()); // PUE
            comprobante.setNoCertificado("00000000000000000000");

            paramFis = paramFiscalesRepository.findByNombre("monedaCfdi");
            comprobante.setMoneda(paramFis.get().getValor_parametro()); // MXN

            paramFis = paramFiscalesRepository.findByNombre("tipoComprobanteCfdi");
            comprobante.setTipoDeComprobante(paramFis.get().getValor_parametro()); //N

            paramFis = paramFiscalesRepository.findByNombre("lugarExpedicionCfdi");
            comprobante.setLugarExpedicion(paramFis.get().getValor_parametro()); // 11800

            paramFis = paramFiscalesRepository.findByNombre("tipoCambioCfdi");
            comprobante.setTipoCambio(new BigDecimal(paramFis.get().getValor_parametro() ) ); // 1

            NominaMotorTotalesDTO nomDto = resultado.getContent().get(0);

            comprobante.setTotal(  nomDto.getTotalNeto() );
            comprobante.setSubTotal( nomDto.getTotalPercepciones() );

            // colocammos los datos del Emisor

            Emisor emisorCfdi = new Emisor();
            emisorCfdi.setRfc(emisor.getRfc());
            emisorCfdi.setNombre( emisor.getRazonSocial() );
            emisorCfdi.setRegimenFiscal(emisor.getRegimen()); 
            comprobante.setEmisor(emisorCfdi);

            EmpleadoEntity empleado = empleadoRepository.getById(  Math.toIntExact( nomDto.getEmpleadoId() ) );

            // colocammos los datos del Receptor
            Receptor receptor = new Receptor();
            receptor.setRfc(nomDto.getRfc() ) ;
            receptor.setNombre(nomDto.getPrimerApellido() +" "+ nomDto.getSegundoApellido() +" " +
                            nomDto.getNombre());

            paramFis = paramFiscalesRepository.findByNombre("usoCfdi");
            receptor.setUsoCFDI(paramFis.get().getValor_parametro());    //  G01

            receptor.setDomicilioFiscalReceptor( empleado.getTelefono() ); // datos faltantes del Receptor
            receptor.setRegimenFiscalReceptor("605"); // datos faltantes del Receptor
            comprobante.setReceptor(receptor); 

            // Agregamos el concepto

            paramFis = paramFiscalesRepository.findByNombre("claveProdServCfdi");
            String clvProdServ = paramFis.get().getValor_parametro();

            paramFis = paramFiscalesRepository.findByNombre("claveUnidadCfdi");
            String clvUnidad = paramFis.get().getValor_parametro();

            paramFis = paramFiscalesRepository.findByNombre("descripcionConceptoCfdi");
            String descConcepto = paramFis.get().getValor_parametro(); // objetoImpCfdi

            paramFis = paramFiscalesRepository.findByNombre("objetoImpCfdi");
            String objetoImp = paramFis.get().getValor_parametro(); 

            Conceptos conceptos = new Conceptos();
            Concepto concepto = new Concepto();
            concepto.setClaveProdServ(clvProdServ);
            concepto.setCantidad(new BigDecimal("1"));
            concepto.setClaveUnidad(clvUnidad);
            concepto.setDescripcion(descConcepto);
            concepto.setValorUnitario( nomDto.getTotalPercepciones() );
            concepto.setImporte( nomDto.getTotalPercepciones() );
            concepto.setObjetoImp( objetoImp );

            conceptos.getConcepto().add(concepto);
            comprobante.setConceptos(conceptos);

            // Agregamos el Complemento de Nomina

        } catch (Exception ex) {
            throw new CfdiException("Error al genera el Comprobante", ex);
        }
        return comprobante;
    }


    // Generar TXT LayOut de los datos de nomina
    private int generaLayOut(Page<NominaMotorTotalesDTO> resultado) {
        int respuesta = 0;
        FileWriter writer;
        try{

            Path carpeta = Paths.get(BASE_STORAGE_PATH, "nomina_empleados");
            Files.createDirectories(carpeta);

            Optional<CfdiEmisoresEntity> emisorT = emisoresRepo.findTopByActivo(true);
            if (!emisorT.isPresent()) {
                throw new CfdiException("El Emisor activo no esta correctamente configurado.");
            }

            CfdiEmisoresEntity emisor = emisorT.get();

            int recibos = resultado.getContent().size();
            Iterator<NominaMotorTotalesDTO> nomIterator = resultado.getContent().iterator();

                int rowNumber = 1;
                while (nomIterator.hasNext()) {

                    NominaMotorTotalesDTO row = nomIterator.next();

                    String nombreArchivo = row.getCurp()+"_"+rowNumber;
                    String pathCompleto = carpeta + File.separator + nombreArchivo +".txt";
                    writer = new FileWriter(pathCompleto);

                    Optional<CfdiSeriesEntity> serieT =seriesRepo.findByIdEmisor(emisor.getId());
                    if (!serieT.isPresent()) {
                            throw new CfdiException("La Serie del Emisor no esta correctamente configurada.");
                        }

                    CfdiSeriesEntity serie = serieT.get();

                    Optional<ParametrosFiscalesEntity> paramFis = paramFiscalesRepository.findByNombre("versionCfdi");
                    if(!paramFis.isPresent()){
                        throw new CfdiException("La Version del CFDI no esta correctamente configurada.");
                    }
                    String verCfdi =  paramFis.get().getValor_parametro();

                    paramFis = paramFiscalesRepository.findByNombre("metodoPagoCfdi");
                    if(!paramFis.isPresent()){
                        throw new CfdiException("El Metodo de pago del CFDI no esta correctamente configurada.");
                    }
                    String metodopago = paramFis.get().getValor_parametro();

                    paramFis = paramFiscalesRepository.findByNombre("tipoComprobanteCfdi");
                    if(!paramFis.isPresent()){
                        throw new CfdiException("El tipo de combrobante del CFDI no esta correctamente configurado.");
                    }
                    String tipoComprobante = paramFis.get().getValor_parametro();

                    paramFis = paramFiscalesRepository.findByNombre("monedaCfdi");
                    if(!paramFis.isPresent()){
                        throw new CfdiException("La moneda del CFDI no esta correctamente configurada.");
                    }
                    String monedaComprobante = paramFis.get().getValor_parametro();

                    paramFis = paramFiscalesRepository.findByNombre("claveEntFed");
                    if(!paramFis.isPresent()){
                        throw new CfdiException("La Clave Entidad Federativa del CFDI no esta correctamente configurada.");
                    }
                    String claveEntFed = paramFis.get().getValor_parametro();

                    // agregar una funcion de validacion de datos fiscales configurados

                    SimpleDateFormat myFormat = new SimpleDateFormat("yyyy-MM-dd");
                    Date myDate = new Date();

                    //Cabecera H1
                    writer.write("H1|");
                    writer.write( serie.getSerie() +"|"+ serie.getFolioActual() +"|"+ verCfdi+"|"+ myFormat.format(myDate) +"|||"+ metodopago +"|||"+ tipoComprobante +"|||||||||||||||||||||"
                                    + monedaComprobante +"||||||||||||||||||||\n");

                    //Cabecera H2
                    writer.write("H2|");
                    writer.write( emisor.getRazonSocial() +"|"+ emisor.getRfc() +"|"+ emisor.getRegimen() +"|||||||||||||||||\n");

                    //Cabecera H3
                    writer.write("H3|");
                    writer.write( "|||||||||||"+ emisor.getPais() +"|||||||||||||\n");

                    EmpleadoEntity empleado = empleadoRepository.getById(  Math.toIntExact( row.getEmpleadoId() ) );

                    Optional<TEFiliacionEntity> teFiliacion = teFiliacionRepository.findByCurp(row.getCurp());

                    if(!teFiliacion.isPresent()){
                        throw new CfdiException("La Filiacion del Empleado {"+row.getCurp()+"} no esta completa.");
                    }

                    TEFiliacionEntity teFiliacionT = teFiliacion.get(); 

                    //Cabecera H4 Receptor
                    writer.write("H4|");
                    writer.write( row.getPrimerApellido() +" "+ row.getSegundoApellido() +" " + row.getNombre()+"|"+row.getRfc()+"|"+"605"+"|||||||||"+"MEX"+"|"+"98089" +"||||||||||||" ) ;
                    writer.write( "\n");

                    //NOMINA12_GENERAL
                    writer.write("NOMINA12_GENERAL|");
                    writer.write("O |"+row.getHasta()+"|"+row.getDesde()+"|"+"2025-09-15"+"| 15 |||||||||||||||" ) ;
                    writer.write( "\n");

                    //NOMINA12_EMISOR
                    writer.write("NOMINA12_EMISOR|");
                    writer.write("|"+"RegistroPatronal"+"| SFI950101DU2 |"+"|||||||||||||||||" ) ;
                    writer.write( "\n");

                    //NOMINA12_ENTIDADSNCF
                    writer.write("NOMINA12_ENTIDADSNCF|");
                    writer.write("|"+"IM "+"| MontoRecursoPropio |" ) ;
                    writer.write( "\n");

                    Optional<NominaBancosEntity> bancoEmp = nomBancosRepository.findByLikeBanco("%"+teFiliacionT.getBanco()+"%");
                    if(!bancoEmp.isPresent()){
                        throw new CfdiException("El banco del Empleado {"+teFiliacionT.getBanco()+"} no esta localizado.");
                    }
                    NominaBancosEntity bancoE = bancoEmp.get();

                    //NOMINA12_RECEPTOR
                    writer.write("NOMINA12_RECEPTOR|");
                    writer.write(row.getCurp()+"|"+row.getNss()+"|"+teFiliacionT.getFechaRegistro()+"|" +"TipoContrato"+"|"+"Sí"+"|"+"TipoJornada"+"|"+"TipoRegimen"+"| "+ empleado.getNumeroEmpleado()
                                 +"|" +  "Departamento" +"|" +  row.getDescPuesto() +"|"+ "RiesgoPuesto"+"|" +"PeriodicidadPago"+"|" +bancoE.getClave() +"|" +teFiliacionT.getCuentaClabe() +"|"
                                 + "SalarioBaseCotApor" +"|" + "SalarioDiarioIntegrado" +"|" + claveEntFed +"|") ;
                    writer.write( "\n");


                    // NOMINA12_PERCEPCIONES NOMINA12_DEDUCCION 
                    int conPercep = 0;
                    int conDeduc = 0;
                    int conOtro = 0;
                    StringBuilder percepAdic = new StringBuilder();
                    StringBuilder deducAdic = new StringBuilder();
                    List<NominaMotorTotalesConceptosDTO> listConceptos = row.getConceptos();
                    for(NominaMotorTotalesConceptosDTO concepto : listConceptos){
                        System.out.println("concepto.getTipoConcepto() : "+concepto.getTipoConcepto());    
                        System.out.println("concepto.getTipoConcepto() : "+concepto.getTipoConcepto().getCodigo());    
                        if(concepto.getTipoConcepto().getCodigo().equals("P")){
                           writer.write("NOMINA12_PERCEPCION|"); 
                           writer.write("TipoPercepcion"+"|"+"0"+concepto.getClaveEstatal() +"|" + concepto.getDescripcion() +"|" +"ImporteExento"+"|"+concepto.getMonto()+"|"   ); 
                           writer.write( "\n");

                           conPercep++;
                           percepAdic.append("P").append(conPercep).append(":").append(concepto.getDesde()).append("-").append(concepto.getHasta()).append("|");

                        }  else if(concepto.getTipoConcepto().getCodigo().equals("D")){
                           writer.write("NOMINA12_DEDUCCION|"); 
                           writer.write("TipoDeduccion"+"|"+"0"+concepto.getClaveEstatal() +"|" + concepto.getDescripcion() +"|" +concepto.getMonto()+"|"  );
                           writer.write( "\n");

                           conDeduc++;
                           deducAdic.append("D").append(conDeduc).append(":").append(concepto.getDesde()).append("-").append(concepto.getHasta()).append("|");

                        } else if(concepto.getTipoConcepto().getCodigo().equals("O")){
                            writer.write("NOMINA12_OTROPAGO|"); 
                            writer.write("TipoOtroPago"+"|"+"0"+concepto.getClaveEstatal() +"|" + concepto.getDescripcion() +"|" +concepto.getMonto()+"|"  );
                            writer.write( "\n");
                            conOtro++;
                        }
                    } // end for

                    Optional<MotorNominaCentroTrabajoEntity> cctOpt = cctRepository.findByClaveCct(row.getClaveCct());
                    String nombreMunicipio = "";
                    if(cctOpt.isPresent()){
                        // revisar el catalogo de centros de trabajo, el campo municipio en unos registros contiene la clave y en otros un string
                      /*   Optional<TipoCatalogoMunicipiosEntity> municipioOpt = tipoCatMunicipiosRepo.getMunicipiosById(32, Integer.parseInt( cctOpt.get().getMunicipio()) );
                        if(municipioOpt.isPresent()){
                            nombreMunicipio = municipioOpt.get().getNombre();
                        }
                            */
                    }

                    paramFis = paramFiscalesRepository.findByNombre("leyendaFiscales1");
                    String leyendaPago = "";
                    if(!paramFis.isPresent()){
                       leyendaPago = paramFis.get().getValor_parametro();
                    }
                    
                    
                    //ADICIONALES
                    writer.write("ADICIONALES|");
                    writer.write(row.getDescClaveFederal() +"|"+ "0" +"|" +row.getClaveCct()  +"|"+ "DEPARTAMENTO" +"|"+ nombreMunicipio +"|"+ "0" + "|"+ row.getDescPuesto() 
                                 +"|" +"|"+ "|"+ " Dato faltante " + "|"+ " Dato faltante " + "|" +leyendaPago + "|");

                    //agregamos los adicionales de percepciones
                    writer.write(percepAdic.toString());
                    
                    //agregamos los adicionales de deducciones
                    writer.write(deducAdic.toString());
                   
                    writer.close();
                    log.info("Termina construccion del TXT");
                    rowNumber++;
                }

                respuesta = 1;
        }catch(Exception ex){
            log.error(ex);
            throw new CfdiException("No es posible generar el documento de los empleados.", ex);
        }    

        return respuesta;
    }

}

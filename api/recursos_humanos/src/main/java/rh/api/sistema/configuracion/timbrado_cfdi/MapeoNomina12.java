package rh.api.sistema.configuracion.timbrado_cfdi;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import rh.api.mapeo_sellado.objeto.cfdi40.excepcion.MapeoExcepcion;
import rh.api.mapeo_sellado.sellado.cfdi40.exception.CfdiException;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesConceptosDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesDTO;
import rh.api.sistema.configuracion.timbrado_cfdi.Beans.NominaDeduccionBean;
import rh.api.sistema.configuracion.timbrado_cfdi.Beans.NominaPercepcionBean;
import rh.core.persistence.model.CfdiEmisoresEntity;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.NominaBancosEntity;
import rh.core.persistence.model.ParametrosFiscalesEntity;
import rh.core.persistence.model.TEFiliacionEntity;
import rh.core.persistence.repository.CfdiEmisoresRepository;
import rh.core.persistence.repository.EmpleadoRepository;
import rh.core.persistence.repository.NominaBancosRepository;
import rh.core.persistence.repository.ParametrosFiscalesRepository;
import rh.core.persistence.repository.TEFiliacionRepository;
import rh.core.utils.Validaciones;

@Service
@Slf4j
public class MapeoNomina12 {
    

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

    public String obtenerComplementosNomina(NominaMotorTotalesDTO nomDto) {

        StringBuilder info = new StringBuilder();
        BigDecimal totalGravadoP = BigDecimal.ZERO;
        BigDecimal totalExentoP = BigDecimal.ZERO;
        String tipoPercepcion = "";
        String tipodeducion = "";
        String clave = "";
        String concepto = "";
        String importeGravado = "";
        String importeExento = "";
        String importe = "";
        int c = 1;
        
        try {
         
            if (nomDto.getConceptos() != null) {
                
                    log.info("Complemento:  Nómina V 1.2 ");
                    String versionNomina = "1.2";
                    //List<NominaIncapacidadEmpleadoBean> listaIncapacidad = NominaIncapacidadEmpleadoDao.listaIncaEmpleado(empleado.getIdEMPLEADOS(), compNom.getNoComplementoNomina());
                    //List<NominaPercepcionEmpleadoBean> listaEmpPer = NominaPercepcionEmpleadoDao.listaPercepcionEmpleado(empleado.getIdEMPLEADOS(), compNom.getNoComplementoNomina());
                    //List<NominaDeduccionEmpleadoBean> listaEmpDeducc = NominaDeduccionEmpleadoV12Dao.listaDeduccionEmpleado(empleado.getIdEMPLEADOS(), compNom.getNoComplementoNomina());
                    //List<NominaEmpleadoJubilacionPensionRetiroV12Bean> listaJubPen = NominaEmpleadoJubilacionPensionRetiroV12Dao.listaJubilacionPensionRetiro(empleado.getIdEMPLEADOS(), compNom.getNoComplementoNomina());
                    //List<NominaEmpleadoSeparacionIndemnizacionV12Bean> listaSIn = NominaEmpleadoSeparacionIndemnizacionV12Dao.listaSeparacionIndemnizacion(empleado.getIdEMPLEADOS(), compNom.getNoComplementoNomina());
                    //List<NominaOtrosPagosEmpleadoV12Bean> listaEmpOtrosPagos = NominaOtrosPagosEmpleadoV12Dao.listaOtrosPagosEmpleado(empleado.getIdEMPLEADOS(), compNom.getNoComplementoNomina());
                    String nDias = "" ; //Validaciones.numeroDecimales(compNom.getNumDiasPagados(), 3, round).toString();
                    String registroPatronal = ""; // ConsultaListasNomina.registroPatronal(serieB.getIdEmisor(), serieB.getIdSerie());

                    Optional<CfdiEmisoresEntity> emisorT = emisoresRepo.findTopByActivo(true);
                    if (!emisorT.isPresent()) {
                        throw new CfdiException("El Emisor activo no esta correctamente configurado.");
                    }

                    CfdiEmisoresEntity emisor = emisorT.get();

                    String numEmpleado = null;
                    if (nomDto.getNumeroEmpleado() != null) {
                        numEmpleado = nomDto.getNumeroEmpleado().toString();
                    } else {
                        throw new MapeoExcepcion("El campo NumEmpleado, no debe de ir vacio ");
                    }

                    String curp = nomDto.getCurp();
                    if (curp == null) {
                        if (Validaciones.validaCURP(curp) == false) {
                            throw new Exception("Valide del CURP (" + curp + ") es incorrecto");
                        }
                        throw new MapeoExcepcion("El campo CURP Empleado, no debe de ir vacio ");
                    }

                    String tipoRegimen = ""; // Dato faltante
                    EmpleadoEntity empleado = empleadoRepository.getById(  Math.toIntExact( nomDto.getEmpleadoId() ) );

                    Optional<TEFiliacionEntity> teFiliacion = teFiliacionRepository.findByCurp(nomDto.getCurp());

                    if(!teFiliacion.isPresent()){
                        throw new CfdiException("La Filiacion del Empleado {"+nomDto.getCurp()+"} no esta completa.");
                    }

                    TEFiliacionEntity teFiliacionT = teFiliacion.get();

                    String clabe = teFiliacionT.getCuentaClabe();
                    if (clabe != null) {
                        if (!clabe.trim().equals("")) {
                            clabe = teFiliacionT.getCuentaClabe().trim();
                        }
                    } else {
                        clabe = "";
                    }

                    Optional<NominaBancosEntity> bancoEmp = nomBancosRepository.findByLikeBanco(teFiliacionT.getBanco());
                    if(!bancoEmp.isPresent()){
                        throw new CfdiException("El banco del Empleado {"+teFiliacionT.getBanco()+"} no esta localizado.");
                    }
                    NominaBancosEntity bancoE = bancoEmp.get();

                    String banco = "";
                        if ( teFiliacionT.getBanco()  != null) {
                            banco = bancoE.getClave().trim();
                        }
                    

                    String riesgoPuesto = "" ; // Dato faltante 
                    String tipoNomina = ""; // Dato faltante 
                    SimpleDateFormat myFormat = new SimpleDateFormat("yyyy-MM-dd");
                    Date myDate = new Date();
                    
                    info.append("<nomina12:Nomina Version=\"").append(versionNomina.trim()).append("\" TipoNomina=\"").append(tipoNomina.trim())
                        .append("\" FechaPago=\"").append( myFormat.format(myDate) ).append("\"");
                    info.append(" FechaInicialPago=\"").append( nomDto.getDesde() ).append("\" FechaFinalPago=\"").append(  nomDto.getHasta() ).append("\"");
                    info.append(" NumDiasPagados=\"").append(nDias.trim()).append("\"");

                    if (nomDto.getTotalPercepciones() != null) {
                        info.append(" TotalPercepciones=\"").append( nomDto.getTotalPercepciones() ).append("\" ");
                    }
                    if (nomDto.getTotalDeducciones() != null) {
                        info.append(" TotalDeducciones=\"").append( nomDto.getTotalDeducciones() ).append("\" ");
                    }
                    //if (listaEmpPer != null) {
                    if (nomDto.getTotalPercepciones() != null) { // Dato faltante de Otros Pagos
                        info.append(" TotalOtrosPagos=\"").append( " OTROS PAGOS ").append("\"  ");
                    }
                    //}

                    info.append(">");

                    info.append("<nomina12:Emisor");
                    /*if (!emisor.getCurpEmi().equals("")) {
                        if (Validaciones.validaCURP(curp)) {
                            info.append(" Curp=\"").append(compNom.getCurpEmi().trim()).append("\"");
                        } else {
                            throw new Exception("Valide del CURP (" + curp + ") es incorrecto");
                        }
                    }*/

                    Optional<ParametrosFiscalesEntity> paramFis = paramFiscalesRepository.findByNombre("claveEntFed");
                    if(!paramFis.isPresent()){
                        throw new CfdiException("El registro patronal del Emisor no esta correctamente configurado.");
                    }
                    String regPatron = paramFis.get().getValor_parametro();

                    if (regPatron.equals("SI")) {
                        if (StringUtils.isNotBlank(regPatron)) {
                            info.append(" RegistroPatronal=\"").append(regPatron.trim()).append("\"");
                        }
                    }
                    /*if (!compNom.getRfcPatronOrigen().equals("")) {
                        info.append(" RfcPatronOrigen=\"").append(compNom.getRfcPatronOrigen().trim()).append("\"");
                    } */
                    info.append(" >");

                    String origenRecurso = null; // Datos Faltantes
                    String montoRecursoPropio= ""; // Datos Faltantes
                    if (StringUtils.isNotBlank(origenRecurso)) {

                        info.append("<nomina12:EntidadSNCF OrigenRecurso=\"").append(origenRecurso.trim() ).append("\" ");
                        if (montoRecursoPropio != null) {
                            if (!montoRecursoPropio.equals("")) {
                                info.append("MontoRecursoPropio=\"").append(montoRecursoPropio).append("\" ");
                            }
                        }

                        info.append("/>");

                    }

                    info.append("</nomina12:Emisor>");

                    info.append("<nomina12:Receptor Curp=\"").append(empleado.getCURP()).append("\"");
                    if (empleado.getNSS().trim() != null) {
                        if (!empleado.getNSS().trim().equals("")) {
                            info.append(" NumSeguridadSocial=\"").append(empleado.getNSS().trim()).append("\"");
                        }
                    }
                    if (teFiliacionT.getFechaRegistro() != null) {
                        if (!teFiliacionT.getFechaRegistro().equals("")) {
                            info.append(" FechaInicioRelLaboral=\"").append(teFiliacionT.getFechaRegistro()).append("\"");
                        }
                    }

                    // Faltantes de Datos    
                    /*int cal = NominaDatosV12.antiguedadNominaV12(empleado.getFECHA_INGRESO().trim(), fechaFinal.trim());
                        //NominaDatosV12.actualizarAntiguedad(cal,empleado.getIdEMPLEADOS());
                        if (!empleado.getANTIGUEDAD().trim().equals("")) {
                            info.append(" Antigüedad=\"P").append(cal).append("W\"");

                        }
                    */
                    
                    log.info("Inicia TipoContrato");
                    info.append(" TipoContrato=\"").append("CLAVE_TIPO_CONTRATO()" ).append("\"");

                    //if (empleado.getSindicalizado() != null) {
                    //    if (!empleado.getSindicalizado().trim().equals("")) {
                            info.append(" Sindicalizado=\"").append("Sí").append("\"");

                    //    }
                    //}

                    String tipoJornada = ""; //Datos faltantes
                    if (tipoJornada != null) {
                        if (!tipoJornada.trim().equals("")) {
                            info.append(" TipoJornada=\"").append(tipoJornada.trim()).append("\"");
                        }
                    }
                    log.info("Inicia TipoRegimen");
                    info.append(" TipoRegimen=\"").append(tipoRegimen).append("\"");
                    info.append(" NumEmpleado=\"").append(numEmpleado).append("\"");

                    String departamento = ""; //Datos faltantes
                    if (departamento != null) {
                        if (!departamento.trim().equals("")) {
                            info.append(" Departamento=\"").append(departamento.trim()).append("\"");

                        }
                    }

                    if (nomDto.getDescPuesto() != null) {
                        if (!nomDto.getDescPuesto().trim().equals("")) {
                            info.append(" Puesto=\"").append(nomDto.getDescPuesto().trim()).append("\"");
                        }
                    }
                    log.info("Inicia RiesgoPuesto");
                    info.append(" RiesgoPuesto=\"").append(riesgoPuesto.trim()).append("\"");//Opcional

                    String periodicidad = ""; //Datos faltantes
                    info.append(" PeriodicidadPago=\"").append(periodicidad).append("\"");
                    if (!banco.isEmpty()) {
                        info.append(" Banco=\"").append(banco).append("\"");
                    }

                    if (!clabe.isEmpty() || clabe.length() != 0) {
                        info.append(" CuentaBancaria=\"").append(clabe).append("\"");
                    }

                    String salarioBaseCotApor = "";//Datos faltantes
                    if (!salarioBaseCotApor.trim().equals("")) {
                        info.append(" SalarioBaseCotApor=\"").append(salarioBaseCotApor.trim()).append("\"");
                    }

                    String salarioDiarioIntegrado = "";//Datos faltantes
                    if (salarioDiarioIntegrado != null) {
                        if (!salarioDiarioIntegrado.trim().equals("")) {
                            info.append(" SalarioDiarioIntegrado=\"").append(salarioDiarioIntegrado.trim()).append("\"");
                        }
                    }
                    log.info("Inicia ClaveEntFed");
                    info.append(" ClaveEntFed=\"").append("ZAC").append("\"");

                
                /*    if (listaSubContratacion != null) {
                        info.append(">");
                        for (NominaSubContratacionEmpleadoBean sub : listaSubContratacion) {
                            info.append("<nomina12:SubContratacion PorcentajeTiempo=\"").append(sub.getPorcentaje()).append("\" RfcLabora=\"").append(sub.getRfcLabora()).append("\"/>");
                        }
                        info.append("</nomina12:Receptor>");
                    } else {*/
                        info.append("/>");
                //    }

                List<NominaPercepcionBean> listaEmpPer = new ArrayList();
                List<NominaDeduccionBean> listaEmpDeducc = new ArrayList();
                List<NominaMotorTotalesConceptosDTO> listConceptos = nomDto.getConceptos();
                    for(NominaMotorTotalesConceptosDTO conceptoTm : listConceptos){

                        if(conceptoTm.getTipoConcepto().equals("PERCEPCION")){
                            NominaPercepcionBean perp = new NominaPercepcionBean();
                            perp.setClaveTipoPercepcion("");
                            perp.setClaveInterna(conceptoTm.getClaveEstatal());
                            perp.setConcepto(conceptoTm.getDescripcion());
                            perp.setMontoExento( conceptoTm.getMonto().toString() );
                            perp.setMontoGravado(  conceptoTm.getMonto().toString() );

                            listaEmpPer.add(perp);

                        }else if(conceptoTm.getTipoConcepto().equals("DEDUCCION")){
                            NominaDeduccionBean deduc = new NominaDeduccionBean();

                            deduc.setClaveTipoDeduccion("");
                            deduc.setClaveInterna(conceptoTm.getClaveEstatal());
                            deduc.setConcepto(conceptoTm.getDescripcion());
                            deduc.setImporteDeduc(conceptoTm.getMonto().toString() );

                            listaEmpDeducc.add(deduc);
                            
                        }
                    }


                    log.info("Inicia Percepciones");
                     
                    if (listaEmpPer != null) {
                        info.append("<nomina12:Percepciones TotalExento=\"").append(totalExentoP).append("\" TotalGravado=\"").append(totalGravadoP).append("\"");

                        if (nomDto.getTotalPercepciones() != null ) {
                            info.append(" TotalSueldos=\"").append(nomDto.getTotalPercepciones().toString() ).append("\" ");
                        }
                       /* if (listaJubPen != null) {
                            info.append(" TotalJubilacionPensionRetiro=\"").append(totalJubilacionPensionRetiro).append("\" ");
                        }
                        if (listaSIn != null) {
                            info.append(" TotalSeparacionIndemnizacion=\"").append(totalSeparacionIndemnizacion).append("\" ");
                        } */
                        info.append(">");

                        for (NominaPercepcionBean per : listaEmpPer) {

                            tipoPercepcion = per.getClaveTipoPercepcion();
                            if (tipoPercepcion == null) {
                                throw new MapeoExcepcion("El campo TipoPercepcion, no debe de ir vacio ");
                            }

                            clave = per.getClaveInterna();
                            if (clave == null) {
                                throw new MapeoExcepcion("El campo Clave" + c + " no debe de ir vacio");
                            }

                            concepto = per.getConcepto();
                            if (concepto == null) {
                                throw new MapeoExcepcion("El campo Concepto" + c + " no debe de ir vacio");
                            }

                            importeGravado = per.getMontoGravado();
                            if (importeGravado == null) {
                                throw new MapeoExcepcion("El campo ImporteGravado" + c + " no debe de ir vacio");

                            }

                            importeExento = per.getMontoExento();
                            if (importeExento == null) {
                                throw new MapeoExcepcion("El campo ImporteExento" + c + " no debe de ir vacio");

                            }

                            //List<NominaEmpleadoAccionesTitulosV12Bean> listaAT = NominaEmpleadoAccionesTitulosV12Dao.listaAsocionTitulos(per.getIdEmpleado(), per.getId());
                            //List<NominaHorasExtraEmpleadoBean> listHorasExEmpleado = NominaHorasExtraEmpleadoV12Dao.listaHorasExtraEmpleado(per.getIdEmpleado(), per.getId());

                            /*if (listaAT != null || listHorasExEmpleado != null) {
                                info.append("<nomina12:Percepcion ImporteExento=\"").append(importeExento.trim()).append("\" ImporteGravado=\"").append(importeGravado.trim()).append("\" Concepto=\"").append(concepto.trim()).append("\" Clave=\"").append(clave.trim()).append("\" TipoPercepcion=\"").append(tipoPercepcion.trim()).append("\">");

                                if (listaAT != null) {
                                    for (NominaEmpleadoAccionesTitulosV12Bean acc : listaAT) {
                                        info.append("<nomina12:AccionesOTitulos ValorMercado=\"").append(acc.getValorMercado()).append("\" PrecioAlOtorgarse=\"").append(acc.getPrecioAlOtorgarse()).append("\"/>");
                                    }

                                }
                                if (listHorasExEmpleado != null) {
                                    for (NominaHorasExtraEmpleadoBean hora : listHorasExEmpleado) {
                                        info.append("<nomina12:HorasExtra Dias=\"").append(hora.getDias()).append("\" ImportePagado=\"").append(hora.getImportePagado()).append("\" HorasExtra=\"").append(hora.getHorasExtra()).append("\" TipoHoras=\"").append(hora.getTipoHorasExtra()).append("\"/>");
                                    }

                                }

                                info.append("</nomina12:Percepcion>");

                            } else {*/

                                info.append("<nomina12:Percepcion ImporteExento=\"").append(importeExento.trim()).append("\" ImporteGravado=\"").append(importeGravado.trim()).append("\" Concepto=\"").append(concepto.trim()).append("\" Clave=\"").append(clave.trim()).append("\" TipoPercepcion=\"").append(tipoPercepcion.trim()).append("\"/>");
                            //}
                        }

                        /*if (listaJubPen != null) {
                            for (NominaEmpleadoJubilacionPensionRetiroV12Bean jn : listaJubPen) {
                                info.append("<nomina12:JubilacionPensionRetiro IngresoAcumulable=\"").append(jn.getIngresoAcumulable()).append("\" IngresoNoAcumulable=\"").append(jn.getIngresoNoAcumulable()).append("\"");

                                if (!jn.getTotalUnaExhibicion().equals("0")) {
                                    info.append(" TotalUnaExhibicion=\"").append(jn.getTotalUnaExhibicion()).append("\"");
                                }
                                if (jn.getTotalUnaExhibicion().equals("0")) {
                                    info.append(" TotalParcialidad=\"").append(jn.getTotalParcialidad()).append("\"");
                                }
                                if (jn.getTotalUnaExhibicion().equals("0")) {
                                    info.append(" MontoDiario=\"").append(jn.getMontoDiario()).append("\"");
                                }
                                info.append("/>");

                            }
                        }

                        if (listaSIn != null) {
                            for (NominaEmpleadoSeparacionIndemnizacionV12Bean s : listaSIn) {
                                info.append("<nomina12:SeparacionIndemnizacion IngresoAcumulable=\"").append(s.getIngresoAcumulable()).append("\" TotalPagado=\"").append(s.getTotalPagado()).append("\" UltimoSueldoMensOrd=\"").append(s.getUltimoSueldoMensOrd()).append("\" NumAñosServicio=\"").append(s.getNumAnosServicio()).append("\" IngresoNoAcumulable=\"").append(s.getIngresoNoAcumulable()).append("\"/>");
                            }
                        } */
                        info.append("</nomina12:Percepciones>");

                    }//if percepciones

                    log.info("Inicia Deducciones");
                    //List<NominaDeduccionEmpleadoBean> listaEmpDeducc = NominaDeduccionEmpleadoDao.listaDeduccionEmpleado(empleado.getIdEMPLEADOS());
           
                    if (listaEmpDeducc != null) {
                        info.append("<nomina12:Deducciones");

                        /*BigDecimal totalOtrD = NominaDatosV12.getOtrosDeducciones(empleado.getIdEMPLEADOS(), decMan, round, compNom.getNoComplementoNomina());
                        if (totalOtrD.signum() > 0) {
                            info.append(" TotalOtrasDeducciones=\"").append(totalOtrD).append("\" ");
                        }
                        BigDecimal totalRetenidosDeducc = NominaDatosV12.impuestosRetenidosDeducciones(empleado.getIdEMPLEADOS(), decMan, round, compNom.getNoComplementoNomina());
                        //totalRetenidosDeducc.compareTo(BigDecimal.ZERO) > 0
                        if (totalRetenidosDeducc.signum() > 0) {
                            info.append(" TotalImpuestosRetenidos=\"").append(totalRetenidosDeducc).append("\" ");
                        }*/
                        info.append(">");

                        for (NominaDeduccionBean deduccion : listaEmpDeducc) {
                            tipodeducion = deduccion.getClaveTipoDeduccion();
                            if (tipodeducion == null) {
                                throw new MapeoExcepcion("El campo TipoDeduccion, no debe de ir vacio ");
                            }

                            clave = deduccion.getClaveInterna();
                            if (clave == null) {
                                throw new MapeoExcepcion("El campo Clave" + c + " no debe de ir vacio");
                            }

                            concepto = deduccion.getConcepto();
                            if (concepto == null) {
                                throw new MapeoExcepcion("El campo Concepto" + c + " no debe de ir vacio");
                            }

                            importe = deduccion.getImporteDeduc();
                            if (importe == null) {
                                throw new MapeoExcepcion("El campo importe " + c + " no debe de ir vacio");
                            }

                            info.append("<nomina12:Deduccion Importe=\"").append(importe.trim()).append("\" Concepto=\"").append(concepto.trim()).append("\" Clave=\"").append(clave.trim()).append("\" TipoDeduccion=\"").append(tipodeducion.trim()).append("\"/>");

                        }
                        info.append("</nomina12:Deducciones>");
                    }//if deduciones

                    log.info("Iniciando OtrosPagos");
                    /*if (listaEmpOtrosPagos != null) {
                        info.append("<nomina12:OtrosPagos>");
                        for (NominaOtrosPagosEmpleadoV12Bean otros : listaEmpOtrosPagos) {

                            NominaSubsidioAlEmpleoV12Bean datos = NominaSubsidioAlEmpleoV12Dao.datosSubEmpleoEmpleado(otros.getIdOtros(), empleado.getIdEMPLEADOS());
                            List<NominaCompensacionV12Bean> listaComSaldo = NominaCompensacionV12Dao.listaCompensacionEmpleoEmpleado(otros.getIdOtros(), empleado.getIdEMPLEADOS());

                            if (datos != null || listaComSaldo != null) {
                                info.append("<nomina12:OtroPago Concepto=\"").append(otros.getConcepto()).append("\" Importe=\"").append(otros.getImporte()).append("\" TipoOtroPago=\"").append(otros.getTiipoOtroPago()).append("\" Clave=\"").append(otros.getClave()).append("\">");

                                if (datos != null) {
                                    info.append("<nomina12:SubsidioAlEmpleo SubsidioCausado=\"").append(datos.getSubsidioCausado()).append("\"/>");
                                }

                                if (listaComSaldo != null) {
                                    for (NominaCompensacionV12Bean copm : listaComSaldo) {

                                        info.append("<nomina12:CompensacionSaldosAFavor RemanenteSalFav=\"").append(copm.getRemanenteSalFav()).append("\" SaldoAFavor=\"").append(copm.getSaldoAFavor()).append("\" Año=\"").append(copm.getAno()).append("\"/>");

                                    }
                                }

                                info.append("</nomina12:OtroPago>");
                            } else {
                                info.append("<nomina12:OtroPago Concepto=\"").append(otros.getConcepto()).append("\" Importe=\"").append(otros.getImporte()).append("\" TipoOtroPago=\"").append(otros.getTiipoOtroPago()).append("\" Clave=\"").append(otros.getClave()).append("\"/>");

                            }

                        }
                        info.append("</nomina12:OtrosPagos>");
                    } */

                    log.info("Inicia Incapacidades");
                    //List<NominaIncapacidadEmpleadoBean> listaIncapacidad = NominaIncapacidadEmpleadoDao.listaIncaEmpleado(empleado.getIdEMPLEADOS());
                    String tipoInca = "";
                    /*if (listaIncapacidad != null) {
                        info.append("<nomina12:Incapacidades>");
                        for (NominaIncapacidadEmpleadoBean inc : listaIncapacidad) {
                            tipoInca = inc.getTipoIncapacidad();
                            info.append("<nomina12:Incapacidad DiasIncapacidad=\"").append(inc.getDias()).append("\" TipoIncapacidad=\"").append(tipoInca.trim()).append("\" ImporteMonetario=\"").append(Validaciones.numeroDecimales(inc.getDescuento(), decMan, round).toString()).append("\"/>");
                        }
                        info.append("</nomina12:Incapacidades>");
                    }*/

                    info.append("</nomina12:Nomina>");
                
            }

            log.info("xml Nómina:    " + info.toString());

        } catch (Exception e) {
            log.error("obtenerComplementosNomina: ", e);
            throw new MapeoExcepcion("Error al intentar generar el compemento de nomina12: " + e);
        }

        return info.toString();
    }
}

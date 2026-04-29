package rh.api.mapeo_sellado.sellado.cfdi40.util;
 
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import org.apache.commons.io.FileUtils;

import rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans.*;

public class SellaUtil {

    public static void main(String[] args) throws Exception {
        Comprobante comprobante = new Comprobante();
        
        NamespaceXML xs = new NamespaceXML("xsi", "", "");
        NamespaceXML pn = new NamespaceXML("cfdi", "http://www.sat.gob.mx/cfd/4", "http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd");
        //NamespaceXML pg20 = new NamespaceXML("pago20", "http://www.sat.gob.mx/Pagos20", "http://www.sat.gob.mx/Pagos20 http://www.sat.gob.mx/sitio_internet/cfd/Pagos/Pagos20.xsd");
        NamespaceXML nomi12 = new NamespaceXML("nomina12", "http://www.sat.gob.mx/nomina12", "http://www.sat.gob.mx/nomina12 http://www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xsd");
        List<NamespaceXML> lln = new ArrayList<NamespaceXML>();
        lln.add(pn);
        //lln.add(pg20);
        lln.add(nomi12);
        
        comprobante.setNamespacesXML(lln);
        //comprobante.setSchemaLocation("http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd http://www.sat.gob.mx/Pagos20 http://www.sat.gob.mx/sitio_internet/cfd/Pagos/Pagos20.xsd");
        comprobante.setVersion("4.0");
        comprobante.setSerie("TEST202112");
        comprobante.setFolio("0001");
        comprobante.setExportacion("01");
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTime(new Date());
        XMLGregorianCalendar xmlgregorianCalendar = DatatypeFactory.newInstance().newXMLGregorianCalendar(gregorianCalendar);
        comprobante.setFecha(xmlgregorianCalendar);
       
        CfdiRelacionados rel3 = new CfdiRelacionados();
        rel3.setTipoRelacion("02");
        CfdiRelacionado rel4 = new CfdiRelacionado();
        rel4.setUUID("00000000-0000-0000-0000-000000000002");
        rel3.getCfdiRelacionado().add(rel4);
        //comprobante.getCfdiRelacionados().add(rel);
        comprobante.getCfdiRelacionados().add(rel3);
        comprobante.setFormaPago("01");
        comprobante.setNoCertificado("00000000000000000000");
        comprobante.setFormaPago("01");
        comprobante.setMetodoPago("PUE");
        comprobante.setCertificado("#CERTIFICADO#");
        comprobante.setSello("#SELLO#");
        comprobante.setSubTotal(new BigDecimal("10.00"));
        comprobante.setMoneda("MXN");
        comprobante.setTipoCambio(new BigDecimal("1"));
        comprobante.setTotal(new BigDecimal("11.60"));
        comprobante.setTipoDeComprobante("I");
        comprobante.setMetodoPago("PUE");
        comprobante.setLugarExpedicion("11800");
        Emisor emisor = new Emisor();
        emisor.setRfc("EKU9003173C9");
        emisor.setNombre("ESCUELA KEMPER URGATE SA DE CV");
        emisor.setRegimenFiscal("601");
        //emisor.setFacAtrAdquirente("0101010101");
        comprobante.setEmisor(emisor);
        Receptor receptor = new Receptor();
        receptor.setRfc("AUR100128NN3");
        receptor.setNombre("AURORIAN SA DE CV");
        receptor.setUsoCFDI("G01");
        receptor.setDomicilioFiscalReceptor("06710");
        receptor.setRegimenFiscalReceptor("601");
        comprobante.setReceptor(receptor);
        Conceptos conceptos = new Conceptos();
        Concepto concepto = new Concepto();
        concepto.setClaveProdServ("01010101");
        concepto.setCantidad(new BigDecimal("1"));
        concepto.setClaveUnidad("C81");
        concepto.setUnidad("PZA");
        concepto.setDescripcion("Concepto de Prueba No 1");
        concepto.setValorUnitario(new BigDecimal("10"));
        concepto.setImporte(new BigDecimal("10"));
        concepto.setObjetoImp("02");
        ImpuestosConcepto impc = new ImpuestosConcepto();
        TrasladosConcepto taslac = new TrasladosConcepto();
        TrasladoConcepto tras = new TrasladoConcepto();
        tras.setBase(new BigDecimal("10"));
        tras.setImporte(new BigDecimal("1.60"));
        tras.setImpuesto("002");
        tras.setTasaOCuota(new BigDecimal("0.160000"));
        tras.setTipoFactor("Tasa");
        taslac.getTraslado().add(tras);
        impc.setTraslados(taslac);
        concepto.setImpuestos(impc);
        ACuentaTerceros terceros = new ACuentaTerceros();
        terceros.setRfcACuentaTerceros("CAAJ850311P85");
        terceros.setNombreACuentaTerceros("Jorge Imar");
        terceros.setRegimenFiscalACuentaTerceros("601");
        terceros.setDomicilioFiscalACuentaTerceros("03800");
        //concepto.setACuentaTerceros(terceros);
        conceptos.getConcepto().add(concepto);
        comprobante.setConceptos(conceptos);
        Impuestos impuestos = new Impuestos();
        impuestos.setTotalImpuestosTrasladados(new BigDecimal("1.60"));
        Traslados traslados = new Traslados();
        Traslado traslado = new Traslado();
        traslado.setBase(new BigDecimal("10.00"));
        traslado.setImporte(new BigDecimal("1.60"));
        traslado.setImpuesto("002");
        traslado.setTasaOCuota(new BigDecimal("0.160000"));
        traslado.setTipoFactor("Tasa");
        traslados.getTraslado().add(traslado);
        impuestos.setTraslados(traslados);
        comprobante.setImpuestos(impuestos);
       // Campo pago20 = new Campo();
      //  pago20.setNombre("PAGO20");
      //  pago20.setTipo("pago20");
      //  pago20.setValor("<pago20:Pagos xmlns:pago20=\"http://www.sat.gob.mx/Pagos20\" Version=\"2.0\"> <pago20:Totales TotalRetencionesIVA=\"480.00\" TotalTrasladosBaseIVA16=\"3000.00\"  TotalTrasladosImpuestoIVA16=\"480.00\" TotalTrasladosBaseIVAExento=\"3000.00\"  MontoTotalPagos=\"3000.00\"/>  <pago20:Pago TipoCambioP=\"1\" NomBancoOrdExt=\"x\" Monto=\"3000.00\" FormaDePagoP=\"01\"        FechaPago=\"2010-01-01T00:00:00\" MonedaP=\"MXN\" NumOperacion=\"x\">       <pago20:DoctoRelacionado MonedaDR=\"MXN\" EquivalenciaDR=\"1.090909\" ImpSaldoInsoluto=\"2000.00\"          ImpPagado=\"3000.00\" ObjetoImpDR=\"02\" ImpSaldoAnt=\"5000.00\" Folio=\"A\" Serie=\"1\"         IdDocumento=\"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa\" NumParcialidad=\"1\">        <pago20:ImpuestosDR>\n            <pago20:RetencionesDR>            <pago20:RetencionDR BaseDR=\"3000.00\" ImpuestoDR=\"002\" TipoFactorDR=\"Tasa\"          TasaOCuotaDR=\"0.160000\" ImporteDR=\"480.00\"/>           </pago20:RetencionesDR>           <pago20:TrasladosDR>              <pago20:TrasladoDR BaseDR=\"3000.00\" ImpuestoDR=\"002\" TipoFactorDR=\"Exento\"/>            <pago20:TrasladoDR BaseDR=\"3000.00\" TasaOCuotaDR=\"0.160000\" ImpuestoDR=\"002\"\n                TipoFactorDR=\"Tasa\" ImporteDR=\"480.00\"/>          </pago20:TrasladosDR>\n          </pago20:ImpuestosDR>\n        </pago20:DoctoRelacionado>\n        <pago20:ImpuestosP>         <pago20:RetencionesP>            <pago20:RetencionP ImpuestoP=\"002\" ImporteP=\"480.00\"/>          </pago20:RetencionesP>       <pago20:TrasladosP>         <pago20:TrasladoP BaseP=\"3000.00\" ImpuestoP=\"002\" TipoFactorP=\"Exento\"/>            <pago20:TrasladoP BaseP=\"3000.00\" ImpuestoP=\"002\" TasaOCuotaP=\"0.160000\"  ImporteP=\"480.00\" TipoFactorP=\"Tasa\"/>         </pago20:TrasladosP>     </pago20:ImpuestosP>      </pago20:Pago>   </pago20:Pagos>");
      
        Campo nomina12 = new Campo();
        nomina12.setNombre("nomina12");
        nomina12.setTipo("nomina12");
        nomina12.setValor("<nomina12:Nomina xmlns:nomina12=\"http://www.sat.gob.mx/nomina12\" FechaFinalPago=\"2024-06-15\" FechaInicialPago=\"2024-06-01\" NumDiasPagados=\"15\" Version=\"1.2\" TipoNomina=\"O\" FechaPago=\"2024-06-15\" TotalPercepciones=\"2482.50\" TotalOtrosPagos=\"17.98\">\n" +
"      <nomina12:Emisor />\n" +
"      <nomina12:Receptor Curp=\"SAAI440412MGRNNS08\" PeriodicidadPago=\"04\" TipoContrato=\"99\" ClaveEntFed=\"GRO\" NumEmpleado=\"131\" TipoRegimen=\"99\" Sindicalizado=\"No\" FechaInicioRelLaboral=\"2021-10-16\" Antigüedad=\"P139W\" TipoJornada=\"01\" Departamento=\"DIF MUNICIPAL\" Puesto=\"MAESTRA TALLERES\" Banco=\"012\" SalarioBaseCotApor=\"2482.5\" />\n" +
"      <nomina12:Percepciones TotalGravado=\"2482.50\" TotalExento=\"0.00\" TotalSueldos=\"2482.50\">\n" +
"        <nomina12:Percepcion ImporteExento=\"0.00\" ImporteGravado=\"2000.00\" Concepto=\"SUELDOS SALARIOS RAYAS Y JORNALES\" Clave=\"001\" TipoPercepcion=\"001\" />\n" +
"        <nomina12:Percepcion ImporteExento=\"0.00\" ImporteGravado=\"482.50\" Concepto=\"OTROS COMPENSACION ORD\" Clave=\"038\" TipoPercepcion=\"038\" />\n" +
"      </nomina12:Percepciones>\n" +
"      <nomina12:OtrosPagos>\n" +
"        <nomina12:OtroPago Importe=\"17.98\" TipoOtroPago=\"999\" Clave=\"999\" Concepto=\"SUBSIDIO PARA EL EMPLEO\">\n" +
"          <nomina12:SubsidioAlEmpleo SubsidioCausado=\"160.35\" />\n" +
"        </nomina12:OtroPago>\n" +
"      </nomina12:OtrosPagos>\n" +
"    </nomina12:Nomina>");
        Complemento porte = new Complemento();
      //  porte.getComplementos().add(pago20);
        porte.getComplementos().add(nomina12);
        comprobante.setComplemento(porte);
        Campo addenda = new Campo();
        addenda.setValor("<add:Addenda>EJEMPLO DE ADDENDA</add:Addenda>");
        addenda.setNombre("add:Adenducha");
        Addenda add = new Addenda();
        NamespaceXML n = new NamespaceXML("add", "http://adenducha.net", "");
        List<NamespaceXML> ll = new ArrayList<NamespaceXML>();
        ll.add(n);
        add.setNamespacesXML(ll);
        add.getAddendas().add(addenda);
        //comprobante.setAddenda(add);
        //
        //
        Cfdi cfdi = new Cfdi();
        cfdi.setComprobante(comprobante);
         CadenaSelloUtils csu =  CadenaSelloUtils.getInstance("cfdv40", "D:/CFDConnect/CSD/EKU90/EKU9003173C9.cer.pem",
                        "D:/CFDConnect/CSD/EKU90/EKU9003173C9.key.pem", "30001000000500003416");
        //String cadenaOriginal = csu.firmarComprobante(comprobante);
        //System.out.println("cadenaOriginal" + cadenaOriginal); 
        Cfdi c = new Cfdi();
        c.setComprobante(comprobante);
        
        //System.out.println(comprobante.getComplemento());
        String cfdiXmli =  CfdXmlUtils.getXmlComprobante(comprobante);
        System.out.println(cfdiXmli);
        System.out.println("##########################################################");
        String cadenaOriginal = csu.generarCadenaOriginal(cfdiXmli);
        System.out.println(cadenaOriginal);
    }


}

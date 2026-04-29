package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans.xmlAdap;
 
import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans.Campo;

import java.io.File;
import java.io.StringReader;
import java.io.StringWriter;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
 
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
  
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

public class CampoAdapXml extends XmlAdapter<Element, Campo> {

    public static void main(String[] args) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true);
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(new File("C:\\CFDConnect\\directorioSalida\\CFD\\EKU9003173C9\\CFDI_EKU9003173C9_ANDI2021.xml"));
        doc.getDocumentElement().normalize();

        System.out.println("Element raíz :" + doc.getDocumentElement().getNodeName());
        NodeList elementsByTagName = doc.getElementsByTagName("cfdi:Complemento");

        int length = elementsByTagName.getLength();
        for (int t = 0; t < length; t++) {
            Node el = elementsByTagName.item(t);
            Element element = (Element) el;
            System.out.println(element.getNodeName());
            CampoAdapXml c = new CampoAdapXml();
            Campo unmarshal = c.unmarshal(element);
            System.out.println(unmarshal);
        }
        
        //************************
        
         Campo pago20 = new Campo();
        pago20.setNombre("PAGO20");
        pago20.setTipo("pago20");
        pago20.setValor("<pago20:Pagos xmlns:pago20=\"http://www.sat.gob.mx/Pagos20\" Version=\"2.0\"> <pago20:Totales TotalRetencionesIVA=\"480.00\" TotalTrasladosBaseIVA16=\"3000.00\"  TotalTrasladosImpuestoIVA16=\"480.00\" TotalTrasladosBaseIVAExento=\"3000.00\"  MontoTotalPagos=\"3000.00\"/>  <pago20:Pago TipoCambioP=\"1\" NomBancoOrdExt=\"x\" Monto=\"3000.00\" FormaDePagoP=\"01\"        FechaPago=\"2010-01-01T00:00:00\" MonedaP=\"MXN\" NumOperacion=\"x\">       <pago20:DoctoRelacionado MonedaDR=\"MXN\" EquivalenciaDR=\"1.090909\" ImpSaldoInsoluto=\"2000.00\"          ImpPagado=\"3000.00\" ObjetoImpDR=\"02\" ImpSaldoAnt=\"5000.00\" Folio=\"A\" Serie=\"1\"         IdDocumento=\"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa\" NumParcialidad=\"1\">        <pago20:ImpuestosDR>\n            <pago20:RetencionesDR>            <pago20:RetencionDR BaseDR=\"3000.00\" ImpuestoDR=\"002\" TipoFactorDR=\"Tasa\"          TasaOCuotaDR=\"0.160000\" ImporteDR=\"480.00\"/>           </pago20:RetencionesDR>           <pago20:TrasladosDR>              <pago20:TrasladoDR BaseDR=\"3000.00\" ImpuestoDR=\"002\" TipoFactorDR=\"Exento\"/>            <pago20:TrasladoDR BaseDR=\"3000.00\" TasaOCuotaDR=\"0.160000\" ImpuestoDR=\"002\"\n                TipoFactorDR=\"Tasa\" ImporteDR=\"480.00\"/>          </pago20:TrasladosDR>\n          </pago20:ImpuestosDR>\n        </pago20:DoctoRelacionado>\n        <pago20:ImpuestosP>         <pago20:RetencionesP>            <pago20:RetencionP ImpuestoP=\"002\" ImporteP=\"480.00\"/>          </pago20:RetencionesP>       <pago20:TrasladosP>         <pago20:TrasladoP BaseP=\"3000.00\" ImpuestoP=\"002\" TipoFactorP=\"Exento\"/>            <pago20:TrasladoP BaseP=\"3000.00\" ImpuestoP=\"002\" TasaOCuotaP=\"0.160000\"  ImporteP=\"480.00\" TipoFactorP=\"Tasa\"/>         </pago20:TrasladosP>     </pago20:ImpuestosP>      </pago20:Pago>   </pago20:Pagos>");
        
        CampoAdapXml c = new CampoAdapXml();
        Element el  = c.marshal(pago20);
        
        
    }

    public Campo unmarshal(Element complemento) throws Exception {
        Campo campoComplemento = new Campo();
        if (complemento.getNodeType() == 1) {
            String nombre = complemento.getNodeName();
            String prefix = "";
            if (nombre.contains(":")) {
                prefix = nombre.substring(0, nombre.indexOf(":"));
            }
            String complementoXml = convertNodeToString(complemento);
            campoComplemento.setNombre(nombre);
            campoComplemento.setTipo(prefix);
            campoComplemento.setValor(complementoXml);
        }

        return campoComplemento;
    }

    private static String convertNodeToString(Node node) {
        try {
                    StringWriter writer = new StringWriter();
                    Transformer trans = TransformerFactory.newInstance().newTransformer();
                    trans.setOutputProperty("omit-xml-declaration", "yes");
                    trans.setOutputProperty("indent", "yes");
                    trans.transform(new DOMSource(node), new StreamResult(writer));
                    return writer.toString();
                  } catch (TransformerException te) {
                    te.printStackTrace();
                    return "";
        }
    }

    @Override
    public Element marshal(Campo campo) throws Exception {
              //return null;
               Element rootElement = null;
             // StringWriter sw = new StringWriter();
            //  JAXB.marshal(campo, sw);
            // String xml = sw.toString();
           
             //System.out.println("marshal:: "+ xml);
               // 3. Prepare DOM Document
               try {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();  
                factory.setNamespaceAware(true);    
                DocumentBuilder builder = factory.newDocumentBuilder();   
                InputSource is = new InputSource(new StringReader( org.apache.commons.lang3.StringEscapeUtils.unescapeHtml4(campo.getValor())));
                Document document = builder.parse(is);
                System.out.println(org.apache.commons.lang3.StringEscapeUtils.unescapeHtml4(campo.getValor()) );
                 
                rootElement = document.getDocumentElement();
               
              System.out.println("rootElement"+ document.toString());
               }catch(Exception es ){
                   es.printStackTrace();
               }
              return rootElement;
    }
}

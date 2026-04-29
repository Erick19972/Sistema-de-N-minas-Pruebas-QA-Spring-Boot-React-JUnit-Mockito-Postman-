 
package rh.api.mapeo_sellado.marshalling;

 
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans.Comprobante;

import java.io.StringWriter;
import java.util.Properties;
import org.glassfish.jaxb.runtime.marshaller.NamespacePrefixMapper;

 
public class MarshallingConPrefijos {
    
    public static String getCfdi(Object comprobante) throws JAXBException{
    
        JAXBContext jaxbContext = JAXBContext.newInstance(Comprobante.class);
        Marshaller marshaller = jaxbContext.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        //marshaller.setProperty(Marshaller.JAXB_FRAGMENT, "http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd");
        //marshaller.setProperty(Marshaller.JAXB_SCHEMA_LOCATION, "http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd http://www.sat.gob.mx/Pagos20 http://www.sat.gob.mx/sitio_internet/cfd/Pagos/Pagos20.xsd");
        marshaller.setProperty(Marshaller.JAXB_SCHEMA_LOCATION, "http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd http://www.sat.gob.mx/nomina12 http://www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xsd");
        
        
        Properties props = new Properties();
        props.put("com.sun.xml.bind.namespacePrefixMapper", "com.integre.mx.selladorcfdiv21.CustomNamespacePrefixMapper"); // Indica la ruta a tu clase
        
        marshaller.setProperty("org.glassfish.jaxb.namespacePrefixMapper", new NamespacePrefixMapper() {
             @Override
            public String getPreferredPrefix(String arg0, String arg1, boolean arg2) {
                 System.out.println(arg0+ " "+arg1);
                
                if("http://www.sat.gob.mx/cfd/4".equals(arg0)){
                    return "cfdi";
                } else if("http://www.sat.gob.mx/Pagos20".equals(arg0)){
                    return "pago20";
                } else if("http://www.sat.gob.mx/nomina12".equals(arg0)){
                    return "nomina12";
                } else {
                    return "xsi";
                }
            }
        });
        
//        marshaller.setProperty("com.sun.xml.bind.namespacePrefixMapper", new CustomNamespacePrefixMapper());
        
        
        StringWriter sw = new StringWriter();
    //JAXB.marshal(comprobante, sw);

        marshaller.marshal(comprobante, sw);
        String xml = sw.toString();
        
        return xml;

    }
}

//
//class CustomNamespacePrefixMapper extends NamespacePrefixMapper{
//    @Override
//    public String getPreferredPrefix(String namespaceUri, String suggestion, boolean isDefaultNamespace ){
//        if("http://www.sat.gob.mx/cfd/4".equals(namespaceUri)){
//            return "cfdi";
//        }
//        
//        return suggestion;
//    }
//}
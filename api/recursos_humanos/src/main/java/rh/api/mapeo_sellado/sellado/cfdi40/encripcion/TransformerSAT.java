package rh.api.mapeo_sellado.sellado.cfdi40.encripcion;

import java.net.URL;

import javax.xml.transform.Templates;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TransformerSAT {

    private static Logger log = LogManager.getLogger(TransformerSAT.class);

    public TransformerSAT() {

    }
    
    
    public Transformer getTransformer(String tipoXsl) throws TransformerConfigurationException {

        log.info("Cargando archivo xslt de Cadena Original(", ") embebido",tipoXsl);
        URL isXsl = null;
        Transformer tmp = null;

     if (tipoXsl.equals("cfdv40")) {

            URL uRL = getURL(tipoXsl, "/cfdi/xslt/cfdi40/cadenaoriginal.xslt");
            //System.out.println("URL :: "+ uRL);
            TransformerFactory factoryl = TransformerFactory.newInstance();
            Templates tCo32 = factoryl.newTemplates(new StreamSource(uRL.toString()));
            Transformer transformerl = tCo32.newTransformer();
            return transformerl;

        } else if (tipoXsl.equals("tfd11")) {

            URL uRL = getURL(tipoXsl, "/tfd/xslt/v1_1/cadenaoriginal_TFD_1_1.xslt");
            System.out.println("URL :: "+ uRL);
            TransformerFactory factoryl = TransformerFactory.newInstance();
            Templates tCo32 = factoryl.newTemplates(new StreamSource(uRL.toString()));
            Transformer transformerl = tCo32.newTransformer();
            return transformerl;

        } else {
            log.error("Los valores para el parámetro tipoXSL solo pueden ser cfdv40, tfd11, se utilizó el valor: " + tipoXsl);
        }

        return tmp;
    }

    private URL getURL(String tipoXsl, String resource) {

        URL isXsl = this.getClass().getClassLoader().getResource(resource);
        log.info("Cargando resource xslt de cadena original");
      
        if (isXsl == null) {
            log.info("Cargando resource xslt de cadena original (" + tipoXsl + ") locación 1");
            System.out.println("URL del recurso XSLT: " + isXsl);
            
            ClassLoader classLoader = TransformerSAT.class.getClassLoader();
            isXsl = classLoader.getResource(resource);
            
            if(isXsl == null) {
                log.info("Cargando resource xslt de cadena original (" + tipoXsl + ") locación 2");
                isXsl = Thread.currentThread().getClass().getResource(resource);
            }
            
            if(isXsl == null) {
                log.info("Cargando resource xslt de cadena original (" + tipoXsl + ") locación 3");
                isXsl = TransformerSAT.class.getResource(resource);
            }
        } 
        return isXsl;
    }

}

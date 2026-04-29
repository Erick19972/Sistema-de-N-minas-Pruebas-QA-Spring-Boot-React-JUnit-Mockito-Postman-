package rh.api.mapeo_sellado.mapeo;


import java.io.File;
import java.net.MalformedURLException;

import java.net.URL;
import java.util.logging.Level;
import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import rh.api.mapeo_sellado.sellado.cfdi40.exception.EncripcionException;

public class SchemaSAT {

    private static Logger log = LogManager.getLogger(SchemaSAT.class);

    public Schema getSchema(String version) {

  URL isXsd = null;
  Schema schema = null;
    try{
         if (version.equals("4.0")) {
          
            URL schemaUrl = getURL2(version, "/cfdi/xsd/cfdi40/cfdv40.xsd");
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            schema = factory.newSchema(schemaUrl);
        } else {
            throw new EncripcionException("Los valores para el parámetro version de XSD solo puede ser [4.0] , se utilizó el valor: "+version);
        }
    }catch(Exception ex){
        log.error("getSchema :: ", ex);
    }  

       return schema;
    }

    private URL getURL(String version, String resource) {
    
        log.info("Cargando resource xslt de cadena original ( "+version+ ") locación 1");
        URL resourceUrl = null;
        URL fileUrl = null;
        try {
            resourceUrl = SchemaSAT.class.getClassLoader().getResource(resource);
            if (resourceUrl != null) {
                log.info("XSD URL (Resource): " + resourceUrl);
            } else {
                log.info("XSD resource not found.");
            }

            File xsdFile = new File(resource); // Replace with your path
            fileUrl = xsdFile.toURI().toURL();

        } catch (MalformedURLException ex) {
            java.util.logging.Logger.getLogger(SchemaSAT.class.getName()).log(Level.SEVERE, null, ex);
        }
        return fileUrl;
    }
    
    
     private URL getURL2(String tipoXsl, String resource) {

        URL isXsl = this.getClass().getClassLoader().getResource(resource);
        log.info("Cargando resource xslt de cadena original");
        
        
         URL fileUrl = null;
        if (isXsl == null) {
            log.info("Cargando resource xslt de cadena original (" + tipoXsl + ") locación 1");
            System.out.println("URL del recurso XSLT: " + isXsl);
            
            ClassLoader classLoader = SchemaSAT.class.getClassLoader();
            isXsl = classLoader.getResource(resource);
            
            if(isXsl == null) {
                log.info("Cargando resource xslt de cadena original (" + tipoXsl + ") locación 2");
                isXsl = Thread.currentThread().getClass().getResource(resource);
            }
            
            if(isXsl == null) {
                log.info("Cargando resource xslt de cadena original (" + tipoXsl + ") locación 3");
                isXsl = SchemaSAT.class.getResource(resource);
            }
            
        }  
        return isXsl;
    }

}

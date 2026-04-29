package rh.api.mapeo_sellado.sellado.cfdi40.util;


import rh.api.mapeo_sellado.sellado.interfaces.CadenaSelloUtilsInterface;
import rh.api.mapeo_sellado.sellado.cfdi40.encripcion.Encripcion;
import rh.api.mapeo_sellado.sellado.cfdi40.exception.EncripcionException;
 
 import org.apache.logging.log4j.LogManager;
 import org.apache.logging.log4j.Logger;
import org.apache.commons.codec.binary.Base64;




public class CadenaSelloUtils implements CadenaSelloUtilsInterface {
    
    private static Logger log = LogManager.getLogger(CadenaSelloUtils.class);
  
  private Encripcion encripcion;
    
  public static CadenaSelloUtils getInstance(String xslCadenaFile, String certFile, String privkeyFile, String certSerie) {
    
        Encripcion enc = new Encripcion(xslCadenaFile,certFile,privkeyFile,certSerie);
        return new CadenaSelloUtils(enc);
  }
  
  private CadenaSelloUtils(Encripcion enc) {

    try {
       this.encripcion = enc;
     } catch (Exception t) {
       throw new EncripcionException("Error inicializando servicio de encripcion: ", t);
    } finally {}
  }
  

  
  public String generarFirmaBase64(String xml) {

return null;
  }
  
  public String generarCadenaOriginal(String xmlAnexo20) {
    try {
        return this.encripcion.getCadena(xmlAnexo20);
    } catch (Exception ex) {
        log.error("generarCadenaOriginal", ex);
    }
    return null;
  }
  
  public String generarCadenaOriginalByVersion(String xmlAnexo20) {
  
     return null;
  }
  
  public String firmarComprobante(Object compBean) {
    return null;
  }
  
  public String generarFirmaBase64UsandoCadenaExistente(String cadena) {

    synchronized (this.encripcion) {
      try {
         
         return Base64.encodeBase64String(this.encripcion.generarFirma(cadena));
       } catch (Exception e) {
        log.error( "Error al generar firma base 64: ", e);
        e.printStackTrace();
         
         throw new EncripcionException( e );
      } finally {}
    } 
  }
  
  public Encripcion getEncripcion() {
    return this.encripcion;
  }
  
  public void setEncripcion(Encripcion paramEncripcion) {
    this.encripcion = paramEncripcion;
  }

    @Override
    public String firmaComprobante(Object paramObject) throws RuntimeException {
        throw new UnsupportedOperationException("Not supported yet."); 
    }

    
}

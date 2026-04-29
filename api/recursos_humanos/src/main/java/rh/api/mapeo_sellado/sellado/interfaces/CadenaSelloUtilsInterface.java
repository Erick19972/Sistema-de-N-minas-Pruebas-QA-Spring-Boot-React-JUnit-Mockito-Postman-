
package rh.api.mapeo_sellado.sellado.interfaces;

public interface CadenaSelloUtilsInterface {
    
    String firmaComprobante(Object paramObject) throws RuntimeException;
    
    String generarFirmaBase64(String paramString) throws RuntimeException;
    
    String generarCadenaOriginal(String paramString) throws RuntimeException;
    
    String generarCadenaOriginalByVersion(String paramString) throws RuntimeException;
        
    String generarFirmaBase64UsandoCadenaExistente(String paramString) throws RuntimeException;
    
}

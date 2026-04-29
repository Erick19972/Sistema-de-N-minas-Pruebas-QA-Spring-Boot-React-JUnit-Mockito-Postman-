package rh.api.mapeo_sellado.objeto.cfdi40.excepcion;

public class DocumentoMalFormadoExcepcion  extends MapeoExcepcion{
    

  public DocumentoMalFormadoExcepcion() {}
  
  public DocumentoMalFormadoExcepcion(String s) {
    super(s);
  }
  
  public DocumentoMalFormadoExcepcion(String s, Throwable throwable) {
    super(s, throwable);
  }
  
  public DocumentoMalFormadoExcepcion(Throwable throwable) {
    super(throwable);
  }
}

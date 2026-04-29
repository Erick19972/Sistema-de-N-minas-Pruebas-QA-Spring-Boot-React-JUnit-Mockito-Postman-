
package rh.api.mapeo_sellado.objeto.cfdi40.excepcion;

public class NoSoporteExcepcion extends MapeoExcepcion {
  private static final long serialVersionUID = 1607979098620768624L;
  
  public NoSoporteExcepcion() {}
  
  public NoSoporteExcepcion(String s) {
    super(s);
  }
  
  public NoSoporteExcepcion(String s, Throwable throwable) {
    super(s, throwable);
  }
  
  public NoSoporteExcepcion(Throwable throwable) {
    super(throwable);
  }
}
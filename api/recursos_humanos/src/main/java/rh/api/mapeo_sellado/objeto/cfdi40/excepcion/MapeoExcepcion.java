
package rh.api.mapeo_sellado.objeto.cfdi40.excepcion;

public class MapeoExcepcion extends RuntimeException {
    
  private static final long serialVersionUID = -7854050960810283427L;
  
  public MapeoExcepcion() {}
  
  public MapeoExcepcion(String s) {
    super(s);
  }
  
  public MapeoExcepcion(String s, Throwable throwable) {
    super(s, throwable);
  }
  
  public MapeoExcepcion(Throwable throwable) {
    super(throwable);
  }
}
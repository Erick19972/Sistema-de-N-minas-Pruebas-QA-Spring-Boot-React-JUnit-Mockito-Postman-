 package rh.api.mapeo_sellado.sellado.cfdi40.exception;
 
 public class EncripcionException extends CfdiException {
   private static final long serialVersionUID = -3639299118274388079L;
   
   public EncripcionException() {}
   
   public EncripcionException(String s) {
    super(s);
   }
   
   public EncripcionException(String s, Throwable throwable) {
     super(s, throwable);
   }
   
   public EncripcionException(Throwable throwable) {
      super(throwable);
   }
 } 
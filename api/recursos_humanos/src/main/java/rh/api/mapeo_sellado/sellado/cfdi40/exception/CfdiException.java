 package rh.api.mapeo_sellado.sellado.cfdi40.exception;
 
 public class CfdiException extends RuntimeException {
   private static final long serialVersionUID = 7935581501582175955L;
   
   public CfdiException() {}
   
   public CfdiException(String s) {
   super(s);
   }
   
   public CfdiException(String s, Throwable throwable) {
   super(s, throwable);
   }
   
   public CfdiException(Throwable throwable) {
    super(throwable);
   }
 }
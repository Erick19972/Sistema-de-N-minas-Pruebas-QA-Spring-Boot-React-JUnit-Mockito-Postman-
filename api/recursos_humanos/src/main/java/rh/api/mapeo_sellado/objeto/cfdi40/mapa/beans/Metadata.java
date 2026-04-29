 package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;
 
 import java.util.List;
 
 public class Metadata {
   private List<Campo> campos;
   
   public List<Campo> getCampos() {
      return this.campos;
   }
   
   public void setCampos(List<Campo> campos) {
      this.campos = campos;
   }
   
   public String toString() {
      return "Metadata{campos=" + this.campos + '}';
   }
 }

 
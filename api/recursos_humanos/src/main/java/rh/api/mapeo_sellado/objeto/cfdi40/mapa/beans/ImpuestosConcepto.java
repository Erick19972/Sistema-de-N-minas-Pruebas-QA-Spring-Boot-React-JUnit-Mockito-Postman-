 package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;
 
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
  
 @XmlAccessorType(XmlAccessType.FIELD)
 @XmlType(name = "", propOrder = {"traslados", "retenciones"})
 public class ImpuestosConcepto
 {
   @XmlElement(name = "Traslados", namespace = "http://www.sat.gob.mx/cfd/4")
   protected TrasladosConcepto traslados;
   @XmlElement(name = "Retenciones", namespace = "http://www.sat.gob.mx/cfd/4")
   protected RetencionesConcepto retenciones;
   
   public TrasladosConcepto getTraslados() {
      return this.traslados;
   }
  
   public void setTraslados(TrasladosConcepto value) {
     this.traslados = value;
   }
  
   public RetencionesConcepto getRetenciones() {
     return this.retenciones;
   }
  
   public void setRetenciones(RetencionesConcepto value) {
      this.retenciones = value;
   }
 }
 
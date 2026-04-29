 package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;
 
 import java.math.BigDecimal;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
 
 @XmlAccessorType(XmlAccessType.FIELD)
 @XmlType(name = "", propOrder = {"retenciones", "traslados"})
 public class Impuestos
 {
   @XmlElement(name = "Retenciones", namespace = "http://www.sat.gob.mx/cfd/4")
   protected Retenciones retenciones;
   @XmlElement(name = "Traslados", namespace = "http://www.sat.gob.mx/cfd/4")
   protected Traslados traslados;
   @XmlAttribute(name = "TotalImpuestosRetenidos")
   protected BigDecimal totalImpuestosRetenidos;
   @XmlAttribute(name = "TotalImpuestosTrasladados")
   protected BigDecimal totalImpuestosTrasladados;
   
   public Retenciones getRetenciones() {
     return this.retenciones;
   }
  
   public void setRetenciones(Retenciones value) {
     this.retenciones = value;
   } 
   public Traslados getTraslados() {
    return this.traslados;
   }
  
   public void setTraslados(Traslados value) {
      this.traslados = value;
   }
  
   public BigDecimal getTotalImpuestosRetenidos() {
     return this.totalImpuestosRetenidos;
   } 
   public void setTotalImpuestosRetenidos(BigDecimal value) {
      this.totalImpuestosRetenidos = value;
   }
  
   public BigDecimal getTotalImpuestosTrasladados() {
     return this.totalImpuestosTrasladados;
   }
  
   public void setTotalImpuestosTrasladados(BigDecimal value) {
      this.totalImpuestosTrasladados = value;
   }
 }
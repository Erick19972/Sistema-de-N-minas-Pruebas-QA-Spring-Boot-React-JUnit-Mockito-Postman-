 package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;
 
 import java.math.BigDecimal;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
  
 @XmlAccessorType(XmlAccessType.FIELD)
 @XmlType(name = "")
 public class Retencion
 {
   @XmlAttribute(name = "Impuesto", required = true)
   protected String impuesto;
   @XmlAttribute(name = "Importe", required = true)
   protected BigDecimal importe;
   
   public String getImpuesto() {
     return this.impuesto;
   } 
   public void setImpuesto(String value) {
      this.impuesto = value;
   }
  
   public BigDecimal getImporte() {
      return this.importe;
   } 
   public void setImporte(BigDecimal value) {
      this.importe = value;
   }
 } 
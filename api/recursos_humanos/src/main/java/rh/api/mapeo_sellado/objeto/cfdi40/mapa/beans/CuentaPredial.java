package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
 
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
 @XmlType(name = "")
 public class CuentaPredial
 {
   @XmlAttribute(name = "Numero", required = true)
   protected String numero;
   
   public String getNumero() {
     return this.numero;
   }
  
   public void setNumero(String value) {
      this.numero = value;
   }
 }

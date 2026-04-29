 package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;
 
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlType;
 
 @XmlAccessorType(XmlAccessType.FIELD)
 @XmlType(name = "")
 public class Emisor
 {
   @XmlAttribute(name = "Rfc", required = true)
   protected String rfc;
   @XmlAttribute(name = "Nombre", required = true)
   protected String nombre;
   @XmlAttribute(name = "RegimenFiscal", required = true)
   protected String regimenFiscal;
   @XmlAttribute(name = "FacAtrAdquirente")
   protected String facAtrAdquirente;
   
   public String getRfc() {
       return this.rfc;
   }
  
   public void setRfc(String value) {
      this.rfc = value;
   }
   public String getNombre() {
     return this.nombre;
   }
  
   public void setNombre(String value) {
     this.nombre = value;
   } 
   public String getRegimenFiscal() {
    return this.regimenFiscal;
   } 
   public void setRegimenFiscal(String value) {
      this.regimenFiscal = value;
   } 
   public String getFacAtrAdquirente() {
     return this.facAtrAdquirente;
   }
  
   public void setFacAtrAdquirente(String value) {
    this.facAtrAdquirente = value;
   }
 } 
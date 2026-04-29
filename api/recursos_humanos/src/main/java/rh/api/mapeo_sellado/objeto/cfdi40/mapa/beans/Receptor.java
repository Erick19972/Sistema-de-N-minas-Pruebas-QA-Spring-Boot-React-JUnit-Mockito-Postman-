 package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;
 
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
  
 @XmlAccessorType(XmlAccessType.FIELD)
 @XmlType(name = "")
 public class Receptor
 {
   @XmlAttribute(name = "Rfc", required = true)
   protected String rfc;
   @XmlAttribute(name = "Nombre", required = true)
   protected String nombre;
   @XmlAttribute(name = "DomicilioFiscalReceptor", required = true)
   protected String domicilioFiscalReceptor;
   @XmlAttribute(name = "ResidenciaFiscal")
   protected String residenciaFiscal;
   @XmlAttribute(name = "NumRegIdTrib")
   protected String numRegIdTrib;
   @XmlAttribute(name = "RegimenFiscalReceptor", required = true)
   protected String regimenFiscalReceptor;
   @XmlAttribute(name = "UsoCFDI", required = true)
   protected String usoCFDI;
   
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
  
   public String getDomicilioFiscalReceptor() {
     return this.domicilioFiscalReceptor;
   } 
   public void setDomicilioFiscalReceptor(String value) {
     this.domicilioFiscalReceptor = value;
   } 
   public String getResidenciaFiscal() {
     return this.residenciaFiscal;
   } 
   public void setResidenciaFiscal(String value) {
     this.residenciaFiscal = value;
   } 
   public String getNumRegIdTrib() {
     return this.numRegIdTrib;
   }
  
   public void setNumRegIdTrib(String value) {
     this.numRegIdTrib = value;
   } 
   public String getRegimenFiscalReceptor() {
     return this.regimenFiscalReceptor;
   } 
   public void setRegimenFiscalReceptor(String value) {
     this.regimenFiscalReceptor = value;
   } 
   public String getUsoCFDI() {
     return this.usoCFDI;
   } 
   public void setUsoCFDI(String value) {
     this.usoCFDI = value;
   }
 }
 
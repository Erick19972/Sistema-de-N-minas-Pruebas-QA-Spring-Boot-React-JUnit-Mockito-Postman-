package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

 
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "")
public class InformacionGlobal
{
  @XmlAttribute(name = "Periodicidad", required = true)
  protected String periodicidad;
  @XmlAttribute(name = "Meses", required = true)
  protected String meses;
  @XmlAttribute(name = "Año", required = true)
  protected short año;
  
  public String getPeriodicidad() {
     return this.periodicidad;
  } 
  public void setPeriodicidad(String value) {
     this.periodicidad = value;
  } 
  public String getMeses() {
      return this.meses;
  } 
  public void setMeses(String value) {
     this.meses = value;
  }
 
  public short getAño() {
      return this.año;
  }
 
  public void setAño(short value) {
      this.año = value;
  }
}
 
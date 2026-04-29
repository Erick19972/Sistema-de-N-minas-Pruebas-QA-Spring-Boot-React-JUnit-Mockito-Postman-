package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
 
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "")
public class InformacionAduaneraParte
{
  @XmlAttribute(name = "NumeroPedimento", required = true)
  protected String numeroPedimento;
  
  public String getNumeroPedimento() {
      return this.numeroPedimento;
  } 
  public void setNumeroPedimento(String value) {
      this.numeroPedimento = value;
  }
} 
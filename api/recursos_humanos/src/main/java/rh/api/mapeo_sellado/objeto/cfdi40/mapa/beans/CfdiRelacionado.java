package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlType;



@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "")
public class CfdiRelacionado {

    @XmlAttribute(name = "UUID", required = true)
    protected String uuid;

    public String getUUID() {
               return this.uuid;
    }

    public void setUUID(String value) {
               this.uuid = value;
    }
}

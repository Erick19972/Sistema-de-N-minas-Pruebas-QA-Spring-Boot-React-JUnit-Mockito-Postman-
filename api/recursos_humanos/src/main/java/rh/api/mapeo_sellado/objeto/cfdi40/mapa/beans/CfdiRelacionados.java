package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;
 

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"cfdiRelacionado"})
public class CfdiRelacionados {

    @XmlElement(name = "CfdiRelacionado", required = true, namespace = "http://www.sat.gob.mx/cfd/4")
    protected List<CfdiRelacionado> cfdiRelacionado;
    @XmlAttribute(name = "TipoRelacion", required = true)
    protected String tipoRelacion;

    public List<CfdiRelacionado> getCfdiRelacionado() {
               if (this.cfdiRelacionado == null) {
                     this.cfdiRelacionado = new ArrayList<>();
        }
               return this.cfdiRelacionado;
    }

    public String getTipoRelacion() {
               return this.tipoRelacion;
    }

    public void setTipoRelacion(String value) {
               this.tipoRelacion = value;
    }
}

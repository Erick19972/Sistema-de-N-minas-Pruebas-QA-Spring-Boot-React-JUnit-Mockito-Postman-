package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"retencion"})
public class Retenciones {

    @XmlElement(name = "Retencion", required = true, namespace = "http://www.sat.gob.mx/cfd/4")
    protected List<Retencion> retencion;

    public List<Retencion> getRetencion() {
        if (this.retencion == null) {
            this.retencion = new ArrayList<>();
        }
        return this.retencion;
    }
}

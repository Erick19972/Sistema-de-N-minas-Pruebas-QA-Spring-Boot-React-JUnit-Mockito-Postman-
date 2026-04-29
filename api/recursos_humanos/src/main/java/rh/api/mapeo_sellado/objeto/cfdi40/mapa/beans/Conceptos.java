package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"concepto"})
public class Conceptos {

    @XmlElement(name = "Concepto", required = true, namespace = "http://www.sat.gob.mx/cfd/4")
    protected List<Concepto> concepto;

    public List<Concepto> getConcepto() {
               if (this.concepto == null) {
                     this.concepto = new ArrayList<>();
        }
               return this.concepto;
    }
}

package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"traslado"})
public class TrasladosConcepto {

    @XmlElement(name = "Traslado", required = true, namespace = "http://www.sat.gob.mx/cfd/4")
    protected List<TrasladoConcepto> traslado;

    public List<TrasladoConcepto> getTraslado() {
        if (this.traslado == null) {
            this.traslado = new ArrayList<>();
        }
        return this.traslado;
    }
}

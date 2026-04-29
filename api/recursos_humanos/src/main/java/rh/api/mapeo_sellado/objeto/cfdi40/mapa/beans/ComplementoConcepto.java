package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

 
import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAnyElement;
 
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans.xmlAdap.CampoAdapXml;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"complementos"})
public class ComplementoConcepto {

    @XmlAnyElement(lax = true)
    @XmlJavaTypeAdapter(CampoAdapXml.class)
    protected List<Campo> complementos;

    public List<Campo> getComplementos() {
               if (this.complementos == null) {
                     this.complementos = new ArrayList<>();
        }
               return this.complementos;
    }

    public String toString() {
               return "ComplementoConcepto :: {complementos=" + this.complementos + '}';
    }
}

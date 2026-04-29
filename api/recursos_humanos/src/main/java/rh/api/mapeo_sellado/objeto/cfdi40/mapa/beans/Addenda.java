package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

 
import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAnyElement;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans.xmlAdap.CampoAdapXml;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"addendas"})
public class Addenda {

    @XmlAnyElement(lax = true)
    @XmlJavaTypeAdapter(CampoAdapXml.class)
    protected List<Campo> addendas;
    @XmlTransient
    private List<NamespaceXML> namespacesXML;

    public List<Campo> getAddendas() {
        if (this.addendas == null) {
            this.addendas = new ArrayList<>();
        }
        return this.addendas;
    }

    public List<NamespaceXML> getNamespacesXML() {
        return this.namespacesXML;
    }

    public void setNamespacesXML(List<NamespaceXML> namespacesXML) {
        this.namespacesXML = namespacesXML;
    }

    public String toString() {
        return "Addenda :: {addendas=" + this.addendas + ", namespacesXML=" + this.namespacesXML + '}';
    }
}

package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "")
public class ACuentaTerceros {

    @XmlAttribute(name = "RfcACuentaTerceros", required = true)
    protected String rfcACuentaTerceros;
    @XmlAttribute(name = "NombreACuentaTerceros", required = true)
    protected String nombreACuentaTerceros;
    @XmlAttribute(name = "RegimenFiscalACuentaTerceros", required = true)
    protected String regimenFiscalACuentaTerceros;
    @XmlAttribute(name = "DomicilioFiscalACuentaTerceros", required = true)
    protected String domicilioFiscalACuentaTerceros;

    public String getRfcACuentaTerceros() {
        return this.rfcACuentaTerceros;
    }

    public void setRfcACuentaTerceros(String value) {
        this.rfcACuentaTerceros = value;
    }

    public String getNombreACuentaTerceros() {
        return this.nombreACuentaTerceros;
    }

    public void setNombreACuentaTerceros(String value) {
        this.nombreACuentaTerceros = value;
    }

    public String getRegimenFiscalACuentaTerceros() {
        return this.regimenFiscalACuentaTerceros;
    }

    public void setRegimenFiscalACuentaTerceros(String value) {
        this.regimenFiscalACuentaTerceros = value;
    }

    public String getDomicilioFiscalACuentaTerceros() {
        return this.domicilioFiscalACuentaTerceros;
    }

    public void setDomicilioFiscalACuentaTerceros(String value) {
        this.domicilioFiscalACuentaTerceros = value;
    }
}

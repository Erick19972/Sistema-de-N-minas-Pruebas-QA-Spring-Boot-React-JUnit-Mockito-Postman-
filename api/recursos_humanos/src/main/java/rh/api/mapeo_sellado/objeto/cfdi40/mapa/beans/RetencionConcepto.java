package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import java.math.BigDecimal;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "")
public class RetencionConcepto {

    @XmlAttribute(name = "Base", required = true)
    protected BigDecimal base;
    @XmlAttribute(name = "Impuesto", required = true)
    protected String impuesto;
    @XmlAttribute(name = "TipoFactor", required = true)
    protected String tipoFactor;
    @XmlAttribute(name = "TasaOCuota", required = true)
    protected BigDecimal tasaOCuota;
    @XmlAttribute(name = "Importe", required = true)
    protected BigDecimal importe;

    public BigDecimal getBase() {
        return this.base;
    }

    public void setBase(BigDecimal value) {
        this.base = value;
    }

    public String getImpuesto() {
        return this.impuesto;
    }

    public void setImpuesto(String value) {
        this.impuesto = value;
    }

    public String getTipoFactor() {
        return this.tipoFactor;
    }

    public void setTipoFactor(String value) {
        this.tipoFactor = value;
    }

    public BigDecimal getTasaOCuota() {
        return this.tasaOCuota;
    }

    public void setTasaOCuota(BigDecimal value) {
        this.tasaOCuota = value;
    }

    public BigDecimal getImporte() {
        return this.importe;
    }

    public void setImporte(BigDecimal value) {
        this.importe = value;
    }
}

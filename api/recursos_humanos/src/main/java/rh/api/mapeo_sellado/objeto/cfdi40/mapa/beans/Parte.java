package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"informacionAduanera"})
public class Parte {

    @XmlElement(name = "InformacionAduanera")
    protected List<InformacionAduaneraParte> informacionAduanera;
    @XmlAttribute(name = "ClaveProdServ", required = true)
    protected String claveProdServ;
    @XmlAttribute(name = "NoIdentificacion")
    protected String noIdentificacion;
    @XmlAttribute(name = "Cantidad", required = true)
    protected BigDecimal cantidad;
    @XmlAttribute(name = "Unidad")
    protected String unidad;
    @XmlAttribute(name = "Descripcion", required = true)
    protected String descripcion;
    @XmlAttribute(name = "ValorUnitario")
    protected BigDecimal valorUnitario;
    @XmlAttribute(name = "Importe")
    protected BigDecimal importe;

    public List<InformacionAduaneraParte> getInformacionAduanera() {
         if (this.informacionAduanera == null) {
          this.informacionAduanera = new ArrayList<>();
        }
         return this.informacionAduanera;
    }

    public String getClaveProdServ() {
         return this.claveProdServ;
    }

    public void setClaveProdServ(String value) {
         this.claveProdServ = value;
    }

    public String getNoIdentificacion() {
         return this.noIdentificacion;
    }

    public void setNoIdentificacion(String value) {
          this.noIdentificacion = value;
    }

    public BigDecimal getCantidad() {
         return this.cantidad;
    }

    public void setCantidad(BigDecimal value) {
         this.cantidad = value;
    }

    public String getUnidad() {
         return this.unidad;
    }

    public void setUnidad(String value) {
         this.unidad = value;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String value) {
        this.descripcion = value;
    }

    public BigDecimal getValorUnitario() {
          return this.valorUnitario;
    }

    public void setValorUnitario(BigDecimal value) {
         this.valorUnitario = value;
    }

    public BigDecimal getImporte() {
        return this.importe;
    }

    public void setImporte(BigDecimal value) {
         this.importe = value;
    }
} 
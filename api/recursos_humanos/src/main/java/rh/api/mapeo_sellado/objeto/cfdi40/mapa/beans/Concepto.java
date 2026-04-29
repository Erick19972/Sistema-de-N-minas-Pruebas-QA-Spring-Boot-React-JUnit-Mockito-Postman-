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
@XmlType(name = "", propOrder = {"impuestos", "aCuentaTerceros", "informacionAduanera", "cuentaPredial", "complementoConcepto", "parte"})
public class Concepto {

    @XmlElement(name = "Impuestos", namespace = "http://www.sat.gob.mx/cfd/4")
    protected ImpuestosConcepto impuestos;
    @XmlElement(name = "ACuentaTerceros", namespace = "http://www.sat.gob.mx/cfd/4")
    protected ACuentaTerceros aCuentaTerceros;
    @XmlElement(name = "InformacionAduanera", namespace = "http://www.sat.gob.mx/cfd/4")
    protected List<InformacionAduanera> informacionAduanera;
    @XmlElement(name = "CuentaPredial", namespace = "http://www.sat.gob.mx/cfd/4")
    protected List<CuentaPredial> cuentaPredial;
    @XmlElement(name = "ComplementoConcepto", namespace = "http://www.sat.gob.mx/cfd/4")
    protected ComplementoConcepto complementoConcepto;
    @XmlElement(name = "Parte", namespace = "http://www.sat.gob.mx/cfd/4")
    protected List<Parte> parte;
    @XmlAttribute(name = "ClaveProdServ", required = true)
    protected String claveProdServ;
    @XmlAttribute(name = "NoIdentificacion")
    protected String noIdentificacion;
    @XmlAttribute(name = "Cantidad", required = true)
    protected BigDecimal cantidad;
    @XmlAttribute(name = "ClaveUnidad", required = true)
    protected String claveUnidad;
    @XmlAttribute(name = "Unidad")
    protected String unidad;
    @XmlAttribute(name = "Descripcion", required = true)
    protected String descripcion;
    @XmlAttribute(name = "ValorUnitario", required = true)
    protected BigDecimal valorUnitario;
    @XmlAttribute(name = "Importe", required = true)
    protected BigDecimal importe;
    @XmlAttribute(name = "Descuento")
    protected BigDecimal descuento;
    @XmlAttribute(name = "ObjetoImp", required = true)
    protected String objetoImp;

    public ImpuestosConcepto getImpuestos() {
               return this.impuestos;
    }

    public void setImpuestos(ImpuestosConcepto value) {
               this.impuestos = value;
    }

    public ACuentaTerceros getACuentaTerceros() {
               return this.aCuentaTerceros;
    }

    public void setACuentaTerceros(ACuentaTerceros value) {
               this.aCuentaTerceros = value;
    }

    public List<InformacionAduanera> getInformacionAduanera() {
               if (this.informacionAduanera == null) {
                     this.informacionAduanera = new ArrayList<>();
        }
               return this.informacionAduanera;
    }

    public List<CuentaPredial> getCuentaPredial() {
               if (this.cuentaPredial == null) {
                     this.cuentaPredial = new ArrayList<>();
        }
               return this.cuentaPredial;
    }

    public ComplementoConcepto getComplementoConcepto() {
               return this.complementoConcepto;
    }

    public void setComplementoConcepto(ComplementoConcepto value) {
               this.complementoConcepto = value;
    }

    public List<Parte> getParte() {
               if (this.parte == null) {
                     this.parte = new ArrayList<>();
        }
               return this.parte;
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

    public String getClaveUnidad() {
               return this.claveUnidad;
    }

    public void setClaveUnidad(String value) {
               this.claveUnidad = value;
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

    public BigDecimal getDescuento() {
             return this.descuento;
    }

    public void setDescuento(BigDecimal value) {
              this.descuento = value;
    }

    public String getObjetoImp() {
              return this.objetoImp;
    }

    public void setObjetoImp(String value) {
           this.objetoImp = value;
    }
}

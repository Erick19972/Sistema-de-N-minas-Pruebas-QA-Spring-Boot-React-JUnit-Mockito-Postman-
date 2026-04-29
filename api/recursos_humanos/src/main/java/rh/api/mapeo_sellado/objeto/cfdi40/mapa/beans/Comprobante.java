package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"informacionGlobal", "cfdiRelacionados", "emisor", "receptor", "conceptos", "impuestos", "complemento", "addenda"})
@XmlRootElement(name = "Comprobante", namespace = "http://www.sat.gob.mx/cfd/4")
public class Comprobante {

    @XmlElement(name = "InformacionGlobal", namespace = "http://www.sat.gob.mx/cfd/4")
    protected InformacionGlobal informacionGlobal;
    @XmlElement(name = "CfdiRelacionados", namespace = "http://www.sat.gob.mx/cfd/4")
    protected List<CfdiRelacionados> cfdiRelacionados;
    @XmlElement(name = "Emisor", required = true , namespace = "http://www.sat.gob.mx/cfd/4")
    protected Emisor emisor;
    @XmlElement(name = "Receptor", required = true, namespace = "http://www.sat.gob.mx/cfd/4")
    protected Receptor receptor;
    @XmlElement(name = "Conceptos", required = true, namespace = "http://www.sat.gob.mx/cfd/4")
    protected Conceptos conceptos;
    @XmlElement(name = "Impuestos", namespace = "http://www.sat.gob.mx/cfd/4")
    protected Impuestos impuestos;
    @XmlElement(name = "Complemento", namespace = "http://www.sat.gob.mx/cfd/4")
    protected Complemento complemento;
    @XmlElement(name = "Addenda", namespace = "http://www.sat.gob.mx/cfd/4")
    protected Addenda addenda;
    @XmlAttribute(name = "Version", required = true)
    protected String version;
    @XmlAttribute(name = "Serie")
    protected String serie;
    @XmlAttribute(name = "Folio")
    protected String folio;
    @XmlAttribute(name = "Fecha", required = true)
    protected XMLGregorianCalendar fecha;
    @XmlAttribute(name = "Sello", required = true)
    protected String sello;
    @XmlAttribute(name = "FormaPago")
    protected String formaPago;
    @XmlAttribute(name = "NoCertificado", required = true)
    protected String noCertificado;
    @XmlAttribute(name = "Certificado", required = true)
    protected String certificado;
    @XmlAttribute(name = "CondicionesDePago")
    protected String condicionesDePago;
    @XmlAttribute(name = "SubTotal", required = true)
    protected BigDecimal subTotal;
    @XmlAttribute(name = "Descuento")
    protected BigDecimal descuento;
    @XmlAttribute(name = "Moneda", required = true)
    protected String moneda;
    @XmlAttribute(name = "TipoCambio")
    protected BigDecimal tipoCambio;
    @XmlAttribute(name = "Total", required = true)
    protected BigDecimal total;
    @XmlAttribute(name = "TipoDeComprobante", required = true)
    protected String tipoDeComprobante;
    @XmlAttribute(name = "Exportacion", required = true)
    protected String exportacion;
    @XmlAttribute(name = "MetodoPago")
    protected String metodoPago;
    @XmlAttribute(name = "LugarExpedicion", required = true)
    protected String lugarExpedicion;
    @XmlAttribute(name = "Confirmacion")
    protected String confirmacion;
    @XmlTransient
    protected List<NamespaceXML> namespacesXML;
    @XmlTransient
    protected String schemaLocation;
    @XmlTransient
    protected String cadenaOriginal;

    public List<NamespaceXML> getNamespacesXML() {
        if (this.namespacesXML == null) {
            this.namespacesXML = new ArrayList<>();
        }
        return this.namespacesXML;
    }

    public void setNamespacesXML(List<NamespaceXML> namespacesXML) {
        this.namespacesXML = namespacesXML;
    }

    public String getSchemaLocation() {
        return this.schemaLocation;
    }

    public void setSchemaLocation(String schemaLocation) {
        this.schemaLocation = schemaLocation;
    }

    public String getCadenaOriginal() {
        return this.cadenaOriginal;
    }

    public void setCadenaOriginal(String cadenaOriginal) {
        this.cadenaOriginal = cadenaOriginal;
    }

    public InformacionGlobal getInformacionGlobal() {
        return this.informacionGlobal;
    }

    public void setInformacionGlobal(InformacionGlobal value) {
        this.informacionGlobal = value;
    }

    public List<CfdiRelacionados> getCfdiRelacionados() {
        if (this.cfdiRelacionados == null) {
            this.cfdiRelacionados = new ArrayList<>();
        }
        return this.cfdiRelacionados;
    }

    public Emisor getEmisor() {
        return this.emisor;
    }

    public void setEmisor(Emisor value) {
        this.emisor = value;
    }

    public Receptor getReceptor() {
        return this.receptor;
    }

    public void setReceptor(Receptor value) {
        this.receptor = value;
    }

    public Conceptos getConceptos() {
        return this.conceptos;
    }

    public void setConceptos(Conceptos value) {
        this.conceptos = value;
    }

    public Impuestos getImpuestos() {
        return this.impuestos;
    }

    public void setImpuestos(Impuestos value) {
        this.impuestos = value;
    }

    public Complemento getComplemento() {
        return this.complemento;
    }

    public void setComplemento(Complemento value) {
        this.complemento = value;
    }

    public Addenda getAddenda() {
        return this.addenda;
    }

    public void setAddenda(Addenda value) {
        this.addenda = value;
    }

    public String getVersion() {
        if (this.version == null) {
            return "4.0";
        }
        return this.version;
    }

    public void setVersion(String value) {
        this.version = value;
    }

    public String getSerie() {
        return this.serie;
    }

    public void setSerie(String value) {
        this.serie = value;
    }

    public String getFolio() {
        return this.folio;
    }

    public void setFolio(String value) {
        this.folio = value;
    }

    public XMLGregorianCalendar getFecha() {
        return this.fecha;
    }

    public void setFecha(XMLGregorianCalendar value) {
        this.fecha = value;
    }

    public String getSello() {
        return this.sello;
    }

    public void setSello(String value) {
        this.sello = value;
    }

    public String getFormaPago() {
        return this.formaPago;
    }

    public void setFormaPago(String value) {
        this.formaPago = value;
    }

    public String getNoCertificado() {
        return this.noCertificado;
    }

    public void setNoCertificado(String value) {
        this.noCertificado = value;
    }

    public String getCertificado() {
        return this.certificado;
    }

    public void setCertificado(String value) {
        this.certificado = value;
    }

    public String getCondicionesDePago() {
        return this.condicionesDePago;
    }

    public void setCondicionesDePago(String value) {
        this.condicionesDePago = value;
    }

    public BigDecimal getSubTotal() {
        return this.subTotal;
    }

    public void setSubTotal(BigDecimal value) {
        this.subTotal = value;
    }

    public BigDecimal getDescuento() {
        return this.descuento;
    }

    public void setDescuento(BigDecimal value) {
        this.descuento = value;
    }

    public String getMoneda() {
        return this.moneda;
    }

    public void setMoneda(String value) {
        this.moneda = value;
    }

    public BigDecimal getTipoCambio() {
        return this.tipoCambio;
    }

    public void setTipoCambio(BigDecimal value) {
        this.tipoCambio = value;
    }

    public BigDecimal getTotal() {
        return this.total;
    }

    public void setTotal(BigDecimal value) {
        this.total = value;
    }

    public String getTipoDeComprobante() {
        return this.tipoDeComprobante;
    }

    public void setTipoDeComprobante(String value) {
        this.tipoDeComprobante = value;
    }

    public String getExportacion() {
        return this.exportacion;
    }

    public void setExportacion(String value) {
        this.exportacion = value;
    }

    public String getMetodoPago() {
        return this.metodoPago;
    }

    public void setMetodoPago(String value) {
        this.metodoPago = value;
    }

    public String getLugarExpedicion() {
        return this.lugarExpedicion;
    }

    public void setLugarExpedicion(String value) {
        this.lugarExpedicion = value;
    }

    public String getConfirmacion() {
        return this.confirmacion;
    }

    public void setConfirmacion(String value) {
        this.confirmacion = value;
    }
}

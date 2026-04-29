package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;

import java.sql.Date;

public class Cfdi {

    private String idDocumento;
    private Comprobante comprobante;
    private Metadata metadata;
    private String cadenaOriginal;
    private Boolean cancelado;
    private Date fechaCancelacion;

    public String getIdDocumento() {
        return this.idDocumento;
    }

    public void setIdDocumento(String idDocumento) {
        this.idDocumento = idDocumento;
    }

    public Comprobante getComprobante() {
        return this.comprobante;
    }

    public void setComprobante(Comprobante comprobante) {
        this.comprobante = comprobante;
    }

    public Metadata getMetadata() {
        return this.metadata;
    }

    public void setMetadata(Metadata metadata) {
        this.metadata = metadata;
    }

    public String getCadenaOriginal() {
        return this.cadenaOriginal;
    }

    public void setCadenaOriginal(String cadenaOriginal) {
        this.cadenaOriginal = cadenaOriginal;
    }

    public Boolean getCancelado() {
        return this.cancelado;
    }

    public Boolean isCancelando() {
        return this.cancelado;
    }

    public void setCancelado(Boolean cancelado) {
        this.cancelado = cancelado;
    }

    public Date getFechaCancelacion() {
        return this.fechaCancelacion;
    }

    public void setFechaCancelacion(Date fechaCancelacion) {
        this.fechaCancelacion = fechaCancelacion;
    }

    public String toString() {
        return "Cfdi : {idDocumento='" + this.idDocumento + '\'' + ", comprobante=" + this.comprobante + ", metadatos=" + this.metadata + ", cadena_original='" + this.cadenaOriginal + '\'' + ", cancelado=" + this.cancelado + ", fechaCancelacion=" + this.fechaCancelacion + '}';
    }
}

package rh.api.sistema.configuracion.filiacion.Dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import rh.core.persistence.model.TEFiliacionEntity;

public class RespuestaFiliacionDTO {

    @JsonProperty("filiacion")
    private TEFiliacionEntity filiacion;

    @JsonProperty("pathDocumento")
    private String pathDocumento;

    @JsonProperty("estatus")
    private String estatus;

    @JsonProperty("tramiteId")
    private Integer tramiteId;

    @JsonProperty("folioTramite")
    private String folioTramite;

    @JsonProperty("idEmpleado")
    private Integer idEmpleado;

    public RespuestaFiliacionDTO() {
    }

    public RespuestaFiliacionDTO(TEFiliacionEntity filiacion, String pathDocumento, String estatus,
                                  Integer tramiteId, String folioTramite, Integer idEmpleado) {
        this.filiacion = filiacion;
        this.pathDocumento = pathDocumento;
        this.estatus = estatus;
        this.tramiteId = tramiteId;
        this.folioTramite = folioTramite;
        this.idEmpleado = idEmpleado;
    }

    public TEFiliacionEntity getFiliacion() {
        return filiacion;
    }

    public void setFiliacion(TEFiliacionEntity filiacion) {
        this.filiacion = filiacion;
    }

    public String getPathDocumento() {
        return pathDocumento;
    }

    public void setPathDocumento(String pathDocumento) {
        this.pathDocumento = pathDocumento;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public Integer getTramiteId() {
        return tramiteId;
    }

    public void setTramiteId(Integer tramiteId) {
        this.tramiteId = tramiteId;
    }

    public String getFolioTramite() {
        return folioTramite;
    }

    public void setFolioTramite(String folioTramite) {
        this.folioTramite = folioTramite;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }
}

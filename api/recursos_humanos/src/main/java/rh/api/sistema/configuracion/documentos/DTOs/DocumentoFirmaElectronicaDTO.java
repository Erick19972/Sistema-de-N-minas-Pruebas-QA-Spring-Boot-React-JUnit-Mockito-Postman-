package rh.api.sistema.configuracion.documentos.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.sql.Date;
import java.util.List;

@Data
@AllArgsConstructor
public class DocumentoFirmaElectronicaDTO {
    private Integer id;
    private Integer idRegistroEmpleado;
    private Integer idTramiteEmpleado;
    private Integer tipoDocumentoId;
    private String rutaDocumento;
    private Date fechaCarga;
    private Boolean validado;
    private Integer usuarioId;
    private Date fechaValidacion;
    private Date fechaActualizacion;
    private String rfc;
    private String nombreTramite;
    private String estatusTramite;
    private String nombreDocumento;
    private String folio;
    private String nombreEmpleado;
    private List<FirmanteInfoDto> firmantes;
    private List<NotaDTO> notas;

    //  Constructor que usa  consulta JPQL
    public DocumentoFirmaElectronicaDTO(
            Integer id,
            Integer idRegistroEmpleado,
            Integer idTramiteEmpleado,
            Integer tipoDocumentoId,
            String rutaDocumento,
            Date fechaCarga,
            Boolean validado,
            Integer usuarioId,
            Date fechaValidacion,
            Date fechaActualizacion,
            String rfc,
            String nombreTramite,
            String estatusTramite,
            String nombreDocumento,
            String folio,
            String nombreEmpleado
    ) {
        this.id                = id;
        this.idRegistroEmpleado= idRegistroEmpleado;
        this.idTramiteEmpleado = idTramiteEmpleado;
        this.tipoDocumentoId   = tipoDocumentoId;
        this.rutaDocumento     = rutaDocumento;
        this.fechaCarga        = fechaCarga;
        this.validado          = validado;
        this.usuarioId         = usuarioId;
        this.fechaValidacion   = fechaValidacion;
        this.fechaActualizacion= fechaActualizacion;
        this.rfc               = rfc;
        this.nombreTramite     = nombreTramite;
        this.estatusTramite   = estatusTramite;
        this.nombreDocumento   = nombreDocumento;
        this.folio             = folio;
        this.nombreEmpleado    = nombreEmpleado;
    }

    // Para Jackson y JPA
    public DocumentoFirmaElectronicaDTO() {}
}

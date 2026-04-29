package rh.api.sistema.configuracion.documentos.DTOs;

import lombok.Data;

import java.util.Date;

@Data
public class FirmanteInfoDto {
    private Integer id;
    private Integer usuarioId;
    private Integer tipoDocumentoId;
    private Integer tipoAccionId;
    private String accionNombre;
    private String usoFirma;
    private Boolean notificar;
    private String usuarioRfc;
    private String usuarioNombre;
    private String puestoName;
    private String unidad;
    private String status;
    private Date fechaFirma;
    private Integer ordenFirma;
}

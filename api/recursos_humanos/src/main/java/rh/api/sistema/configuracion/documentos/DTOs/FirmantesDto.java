package rh.api.sistema.configuracion.documentos.DTOs;

import lombok.Data;

@Data
public class FirmantesDto {
    private Integer id;
    private Integer usuarioId;
    private Integer tipoDocumentoId;
    private Integer tipoAccionId;
    private String usoFirma;
    private Boolean notificar;
    private Integer orden;
    private String puesto;
    private String unidad;
}

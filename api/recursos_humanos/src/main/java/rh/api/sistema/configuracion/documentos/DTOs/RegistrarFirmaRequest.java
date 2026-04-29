package rh.api.sistema.configuracion.documentos.DTOs;

import lombok.Data;

@Data
public class RegistrarFirmaRequest {
    private Integer documentoId;
    private Integer firmanteId;
    private Integer usuarioId;
}

package rh.api.control_asistencia.justificantes.dto;

import lombok.Data;

@Data
public class RechazoRequest {
    private Long usuarioAprobadorId;
    private String motivoRechazo;
}
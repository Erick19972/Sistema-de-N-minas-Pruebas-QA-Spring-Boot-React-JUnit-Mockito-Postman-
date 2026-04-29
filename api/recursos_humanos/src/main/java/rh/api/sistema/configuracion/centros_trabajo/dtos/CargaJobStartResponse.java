package rh.api.sistema.configuracion.centros_trabajo.dtos;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CargaJobStartResponse {
    private String jobId;
    private String mensaje;
}


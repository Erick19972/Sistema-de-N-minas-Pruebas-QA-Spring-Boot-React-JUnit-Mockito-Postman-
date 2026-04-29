package rh.api.sistema.configuracion.centros_trabajo.dtos;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CargaJobStatusResponse {
    private String jobId;
    private String estado;
    private String mensaje;
    private Integer totalLeidas;
    private Integer insertados;
    private Integer actualizados;
    private Integer duplicados;
    private Integer conError;
}

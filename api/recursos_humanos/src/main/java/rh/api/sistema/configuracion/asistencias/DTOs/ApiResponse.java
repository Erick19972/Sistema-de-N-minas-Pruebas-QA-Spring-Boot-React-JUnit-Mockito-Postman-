package rh.api.sistema.configuracion.asistencias.DTOs;

import java.time.Instant;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponse<T> {
    private String mensaje;
    private T data;
    private Instant timestamp;
}
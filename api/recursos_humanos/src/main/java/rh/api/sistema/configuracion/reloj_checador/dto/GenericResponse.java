package rh.api.sistema.configuracion.reloj_checador.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GenericResponse<T> {
    private String message;
    private T data;
}

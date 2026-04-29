package rh.api.sistema.configuracion.asistencias.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TipoAsistenciaRequest {
    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 150, message = "El nombre no debe exceder 150 caracteres.")
    private String nombre;
}

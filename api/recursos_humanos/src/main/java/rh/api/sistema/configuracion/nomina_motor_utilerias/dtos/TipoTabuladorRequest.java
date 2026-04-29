package rh.api.sistema.configuracion.nomina_motor_utilerias.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TipoTabuladorRequest {
    private Integer tipoId;
    private String  nombre;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate desde;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hasta;
    

    private Boolean isActivo;
    private String  descripcion;
}
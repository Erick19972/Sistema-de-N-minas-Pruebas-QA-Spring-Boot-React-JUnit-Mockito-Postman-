package rh.api.sistema.configuracion.nomina_motor_tabuladores.dto;

import lombok.Data;

@Data
public class TabuladorDTO {
    private String cveFed;
    private String puesto;
    private String categoria;
    private String percepcionCode;
    private Double ammount;
}
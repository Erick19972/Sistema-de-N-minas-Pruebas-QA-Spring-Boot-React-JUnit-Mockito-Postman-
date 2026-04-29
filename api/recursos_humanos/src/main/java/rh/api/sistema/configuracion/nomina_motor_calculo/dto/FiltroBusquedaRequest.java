package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import lombok.Data;

@Data
public class FiltroBusquedaRequest {
    private String campo;
    private String operador;
    private String valor;
}

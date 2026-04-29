package rh.api.sistema.configuracion.nomina_motor_calculo.dto;


import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoDato;

@Data
public class NominaMotorParametroDTO {
    private Long id;
    private Integer desde;
    private Integer hasta;
    private String clave;
    private String valor;
    private String descripcion;
    private TipoDato tipoDato;
}

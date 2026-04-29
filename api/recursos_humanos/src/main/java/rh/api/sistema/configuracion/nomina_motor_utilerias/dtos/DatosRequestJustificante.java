package rh.api.sistema.configuracion.nomina_motor_utilerias.dtos;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DatosRequestJustificante {

    private String motivo;
    private String prefijo;
    private String rfc;
    private String nombres;
    private String p_apellido;
    private String s_apellido;
    private String carga;
    private String adscripcion;
    private String cct;
    private String jefe;
    private String hora_inicio;
    private String hora_fin;
    
}

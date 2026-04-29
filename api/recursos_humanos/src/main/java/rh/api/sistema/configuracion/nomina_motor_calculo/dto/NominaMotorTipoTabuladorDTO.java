package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * DTO para la entidad NominaMotorTipoTabulador.
 * Representa un tipo de tabulador de nómina sin exponer detalles de persistencia.
 */
@Data
public class NominaMotorTipoTabuladorDTO implements Serializable {

    private Long id;
    private Integer tipoId;
    private String nombre;
    private Integer desde;
    private Integer hasta;
    private Boolean isActivo;
    private String descripcion;
    private LocalDateTime fechaCarga;
    private Integer usuarioIdCreacion;
}

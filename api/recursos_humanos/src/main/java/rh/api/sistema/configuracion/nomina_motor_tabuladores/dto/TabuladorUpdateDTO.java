package rh.api.sistema.configuracion.nomina_motor_tabuladores.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TabuladorUpdateDTO {
    private Long cveFedId;
    private Long puestoId;
    private Long categoriaId;
    private Long percepcionId;
    private Long tipoTabuladorId;
    private BigDecimal ammount;
}
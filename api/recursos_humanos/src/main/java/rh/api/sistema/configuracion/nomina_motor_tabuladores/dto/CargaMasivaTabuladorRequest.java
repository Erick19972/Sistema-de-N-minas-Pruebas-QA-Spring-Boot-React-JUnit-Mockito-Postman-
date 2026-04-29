package rh.api.sistema.configuracion.nomina_motor_tabuladores.dto;

import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_tipo_tabulador.TipoTabuladorRequestDos; // Corregido
import java.util.List;

@Data
public class CargaMasivaTabuladorRequest {
    private TipoTabuladorRequestDos tipoTabulador;
    private List<TabuladorDTO> tabuladores;
}
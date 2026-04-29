package rh.api.sistema.configuracion.nomina_motor_tabuladores.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Data
public class TabuladorFilaDTO {
    private String cveFed;
    private String puesto;
    private String categoria;
    private Long tipoTabuladorId;
    private String tipoTabuladorNombre;
    // Un mapa para almacenar dinámicamente las percepciones: "código_percepcion": monto
    private Map<String, BigDecimal> percepciones = new HashMap<>();
}
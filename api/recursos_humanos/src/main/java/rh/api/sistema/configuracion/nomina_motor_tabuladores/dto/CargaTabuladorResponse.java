package rh.api.sistema.configuracion.nomina_motor_tabuladores.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class CargaTabuladorResponse {
    private int totalProcesados;
    private int totalInsertados;
    private int totalActualizados;
    private int totalOmitidos;
    private List<Map<String, Object>> errores;
}
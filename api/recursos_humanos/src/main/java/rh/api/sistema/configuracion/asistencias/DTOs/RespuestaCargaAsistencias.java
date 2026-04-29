package rh.api.sistema.configuracion.asistencias.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data @NoArgsConstructor @AllArgsConstructor
public class RespuestaCargaAsistencias {
    private int procesadas;
    private int insertadas;
    private int omitidas;
    private List<Map<String,Object>> errores;
}

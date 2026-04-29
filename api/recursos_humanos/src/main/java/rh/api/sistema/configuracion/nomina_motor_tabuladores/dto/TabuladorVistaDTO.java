package rh.api.sistema.configuracion.nomina_motor_tabuladores.dto;

import lombok.Data;
import java.util.List;

@Data
public class TabuladorVistaDTO {
    // Lista de todos los códigos de percepción para las columnas de la tabla
    private List<String> headers;
    // Lista de todas las filas de datos
    private List<TabuladorFilaDTO> filas;
}
package rh.api.sistema.configuracion.nomina_motor_utilerias.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RespuestaCargaTabulador {
    private int totalRegistros;
    private int exitosos;
    private int conError;
    private List<String> errores = new ArrayList<>();


    private RespuestaCargaTabulador convertir(ResultadoCarga r) {
        return new RespuestaCargaTabulador(
                r.getTotalRegistros(),
                r.getExitosos(),
                r.getConError(),
                r.getErrores()
        );
    }

}

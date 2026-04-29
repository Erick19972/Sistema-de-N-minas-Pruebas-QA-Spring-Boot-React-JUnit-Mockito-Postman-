package rh.api.sistema.configuracion.centros_trabajo.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoCargaCentrosDTO {
    private int totalFilasLeidas;
    private int insertados;
    private int actualizados;
    private int duplicados;
    private int conError;
    @Builder.Default
    private List<String> errores = new ArrayList<>();
}

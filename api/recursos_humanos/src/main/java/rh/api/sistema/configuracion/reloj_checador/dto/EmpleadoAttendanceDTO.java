package rh.api.sistema.configuracion.reloj_checador.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class EmpleadoAttendanceDTO {
    private PersonInfoDTO personInfo;
    private List<AttendanceMovimientoDTO> movimientos = new ArrayList<>();
}

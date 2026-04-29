package rh.api.sistema.configuracion.reloj_checador.dto;

import lombok.Data;

@Data
public class AttendanceMovimientoDTO {
    private String date;
    private String beginTime;
    private String endTime;
    private String attendanceStatus;
}

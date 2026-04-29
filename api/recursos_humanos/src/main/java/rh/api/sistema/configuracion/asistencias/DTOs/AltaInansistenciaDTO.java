package rh.api.sistema.configuracion.asistencias.DTOs;


import lombok.Data;

import java.time.LocalTime;
import java.util.Date;

@Data
public class AltaInansistenciaDTO {

    private Integer registroInasistenciaId;
    private Integer idNumeroEmpleado;
    private Date fechaInicio;
    private Date fechaFin;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer tipoAsistenciaId;
    private Integer periodoAplicacion;

}

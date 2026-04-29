package rh.api.sistema.configuracion.tramiteEmpleado;

import java.sql.Date;

public interface TramiteFiltroDTO {
    String getFolio();
    String getRfc();
    String getNombre();
    String getTramite();
    Date getFechaInicio();
    Date getFechaFin();
    String getEstatus();
    Integer getEmpleadoTramiteId(); // te.id
    Integer getTipoTramiteId();
    Integer getIdEmpleado();
    Boolean getConOrden();
    Boolean getConVacante();
}

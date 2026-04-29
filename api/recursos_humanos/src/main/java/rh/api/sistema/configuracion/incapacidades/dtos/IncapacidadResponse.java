package rh.api.sistema.configuracion.incapacidades.dtos;

import lombok.Data;

import java.util.Date;

@Data
public class IncapacidadResponse {
    private Integer id;

    // campos actuales del registro
    private String claveCCT;
    private String numeroSerieIncapacidad;
    private Date desde;
    private Date hasta;
    private Integer diasIncapacidad;
    private String estatus;
    private String motivo;
    private String puesto;
    private Double sueldoDiario;

    // IDs crudos (útiles para depurar/compatibilidad)
    private Integer empleadoTitularId;
    private Integer empleadoInterinoId;
    private Integer puestoId;
    private Integer puestoInterinoId;

    // Objetos enriquecidos
    private EmpleadoResumenDTO empleadoTitular;
    private EmpleadoResumenDTO empleadoInterino;
    private PuestoResumenDTO puestoTitular;
    private PuestoResumenDTO puestoInterino;
}

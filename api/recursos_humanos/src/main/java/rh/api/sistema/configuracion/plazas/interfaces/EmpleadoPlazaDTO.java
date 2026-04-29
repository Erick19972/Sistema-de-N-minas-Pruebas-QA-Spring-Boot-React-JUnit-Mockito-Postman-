package rh.api.sistema.configuracion.plazas.interfaces;

import lombok.*;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosPuestosResponse;

@Data
public class EmpleadoPlazaDTO {
    
    private Long id;
    //private Long puestoId;
    private DatosPuestosResponse puesto;
    
    private String plazaConcat;
    private String claveCct;

    private String clavePresupuestal;

    private String conPlaza;

    private int horas;

    private String categoriaPuesto;

    private String subUnidad;

    private String codigoPago;

    private String unidad;

    private String desde;

    private String hasta;

    private String region;

}

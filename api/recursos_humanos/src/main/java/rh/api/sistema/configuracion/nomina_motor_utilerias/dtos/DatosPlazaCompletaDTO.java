package rh.api.sistema.configuracion.nomina_motor_utilerias.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCatPuestosDTO;

@Data
public class DatosPlazaCompletaDTO {

    private Long plaza_id;
    private String claveCct;
    private String cvefed;
    private Long puesto_id;
    private String puestoName;
    private String categoriaName;
    private String plaza;
    private String codigoPago;
    private String unidad;
    private String subUnidad;
    private String estatus;
    private Long cct_id;
    private Integer hora;
    private Long tipo_plaza_id;
    private String nombreTipoPlaza;

    private DatosCatPuestosDTO puesto;


    public DatosPlazaCompletaDTO(Long plaza_id, String claveCct, String cvefed, String puestoName, String categoriaName,
                                 String plaza, String codigoPago, String unidad, String subUnidad,Long cct_id,Long puesto_id, Integer hora,
                                 Long tipo_plaza_id, String nombreTipoPlaza) {
        this.plaza_id = plaza_id;
        this.claveCct = claveCct;
        this.cvefed = cvefed;
        this.puestoName = puestoName;
        this.categoriaName = categoriaName;
        this.plaza = plaza;
        this.codigoPago = codigoPago;
        this.unidad = unidad;
        this.subUnidad = subUnidad;
        this.cct_id = cct_id;
        this.puesto_id = puesto_id;
        this.hora = hora;
        this.tipo_plaza_id = tipo_plaza_id;
        this.nombreTipoPlaza = nombreTipoPlaza;
    }

    public DatosPlazaCompletaDTO(Long plaza_id, String claveCct, String cvefed, String puestoName, String categoriaName,
                                 String plaza, String codigoPago, String unidad, String subUnidad, String estatus) {
        this.plaza_id = plaza_id;
        this.claveCct = claveCct;
        this.cvefed = cvefed;
        this.puestoName = puestoName;
        this.categoriaName = categoriaName;
        this.plaza = plaza;
        this.codigoPago = codigoPago;
        this.unidad = unidad;
        this.subUnidad = subUnidad;
        this.estatus = estatus;
    }

}

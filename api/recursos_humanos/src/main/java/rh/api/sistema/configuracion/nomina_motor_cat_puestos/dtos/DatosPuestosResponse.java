package rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class DatosPuestosResponse {
    
    public Integer catPuestoId;
    public Integer puestoId  ;
    public Integer claveFederalId;
    public Integer categoriaId ;
    public String cvefed;
    public String puestoName;
    public String categoriaName ;

    public Integer modeloId  ;
    public String modelo;
    public String subModelo;
}

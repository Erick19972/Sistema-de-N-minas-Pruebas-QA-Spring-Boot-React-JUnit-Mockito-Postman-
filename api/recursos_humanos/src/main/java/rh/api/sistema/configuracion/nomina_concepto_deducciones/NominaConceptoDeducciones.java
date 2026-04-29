package rh.api.sistema.configuracion.nomina_concepto_deducciones;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class NominaConceptoDeducciones {

    private Integer id;
    private Integer empleadoId;
    private String claveTipoDeduccion;
    private String claveInterna;
    private String concepto;
    private Double monto;
    private Integer tipoNominaId;
    private Integer tipoCalculoId;

}

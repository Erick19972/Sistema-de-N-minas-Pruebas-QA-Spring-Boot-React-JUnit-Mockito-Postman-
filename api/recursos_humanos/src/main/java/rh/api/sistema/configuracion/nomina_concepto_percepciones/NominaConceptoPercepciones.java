package rh.api.sistema.configuracion.nomina_concepto_percepciones;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class NominaConceptoPercepciones {

    private Integer id;
    private Integer empleadoId;
    private String claveTipoPercepcion;
    private String claveInterna;
    private String concepto;
    private Double montoGravado;
    private Double montoExento;
    private Integer tipoNominaId;
    private Integer tipoCalculoId;

}

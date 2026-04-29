package rh.api.sistema.configuracion.timbrado_cfdi.Beans;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NominaPercepcionBean {
    
    private String claveTipoPercepcion;
    private String claveInterna;
    private String concepto;
    private String montoGravado;
    private String montoExento;
}

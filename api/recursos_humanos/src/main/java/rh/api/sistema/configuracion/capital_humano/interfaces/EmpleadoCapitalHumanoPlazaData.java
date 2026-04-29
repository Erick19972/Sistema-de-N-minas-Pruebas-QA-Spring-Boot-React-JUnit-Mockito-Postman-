package rh.api.sistema.configuracion.capital_humano.interfaces;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmpleadoCapitalHumanoPlazaData {
    
    private Integer empleadoId;
    private Long capitalHumanoPlazaId;
    private Date fechaInicio;
    private Date fechaFin;
}

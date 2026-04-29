package rh.api.sistema.configuracion.empleado.interfaces;

import java.util.List;

import rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces.PercepcionesTabuladorBaseConPlanDTO;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmpleadoPlazaConceptosResponse  extends EmpleadoPlazaResponse{

     List<PercepcionesTabuladorBaseConPlanDTO> conceptos_plaza;

}

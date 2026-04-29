package rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos;

import lombok.Data;
import rh.core.persistence.model.NominaMotorTabuladoresEntity;

@Data
public class TabuladorSueldoInterinoDTO {

  NominaMotorTabuladoresEntity tabulador;
  DatosCatPuestosDTO puesto;

}

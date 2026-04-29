package rh.api.sistema.configuracion.filiacion;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.FiliacionEntity;

@Getter
@Setter
@ToString
public class FiliacionEmpleado {

    private FiliacionEntity filiacionEntity;
    private EmpleadoEntity empleado;
}

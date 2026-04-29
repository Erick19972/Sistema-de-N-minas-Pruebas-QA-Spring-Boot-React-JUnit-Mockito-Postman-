package rh.api.sistema.configuracion.fup.interfaces;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import rh.core.persistence.model.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class FupData {

    private FupEntity fup;

    private Integer idTramiteEmpleado;

    private List<MovimientosFupEntity> movimientosFupEntities = new ArrayList<>();

    private List<FupPlazasNomina> plazasNominasFupEntities = new ArrayList<>();

    private List<TipoMovimientoFupEntity> tipoMovimientoFupEntities = new ArrayList<>();

    private List<SustituidoFupEntity> sustituidoFupEntities = new ArrayList<>();

    private List<RecursoFupEntity> recursoFupEntities = new ArrayList<>();

}

package rh.api.sistema.configuracion.nomina_tipos_nomina;

import java.util.List;
import rh.core.persistence.model.TipoNominaConceptoEntity;
import rh.core.persistence.model.TipoNominaEntity;

public class TipoNominaConceptosDTO {
    private Integer tipoNominaId;
    private List<Integer> percepcionIds;
    private TipoNominaEntity tipoNomina;
    private List<TipoNominaConceptoEntity> conceptos;

    public Integer getTipoNominaId() {
        return tipoNominaId;
    }

    public void setTipoNominaId(Integer tipoNominaId) {
        this.tipoNominaId = tipoNominaId;
    }

    public List<Integer> getPercepcionIds() {
        return percepcionIds;
    }

    public void setPercepcionIds(List<Integer> percepcionIds) {
        this.percepcionIds = percepcionIds;
    }

    public TipoNominaEntity getTipoNomina() {
        return tipoNomina;
    }

    public void setTipoNomina(TipoNominaEntity tipoNomina) {
        this.tipoNomina = tipoNomina;
    }

    public List<TipoNominaConceptoEntity> getConceptos() {
        return conceptos;
    }

    public void setConceptos(List<TipoNominaConceptoEntity> conceptos) {
        this.conceptos = conceptos;
    }
}

package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

@ToString
@Embeddable
@Data
public class TabuladorPK implements Serializable {

    //@Column(name="categoria_id")
    private Long categoriaId;

    //@Column(name="cve_fed_id")
    private Long cveFedId;

    //@Column(name="puesto_id")
    private Long puestoId;

    //@Column(name="percepcion_id")
    private Long percepcionId;

    private Long tipoTabuladorId;

}

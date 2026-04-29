package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "puesto_jerarquia")
public class PuestoJerarquiaEntity {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "puesto_id")
    private Integer puestoId;

    @Column(name = "puesto_superior_id")
    private Integer puestoSuperiorId;
}

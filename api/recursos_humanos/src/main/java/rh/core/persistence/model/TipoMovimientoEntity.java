package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "tipo_movimiento")
public class TipoMovimientoEntity {

    @Id
    @Column(name = "id_tipo_movimiento")
    private String idTipoMovimiento;

    @Column(name = "descripcion_larga")
    private String descripcionLarga;

    @Column(name = "descripcion_corta")
    private String descripcionCorta;

    @Column(name = "documentacion")
    private String documentacion;

}

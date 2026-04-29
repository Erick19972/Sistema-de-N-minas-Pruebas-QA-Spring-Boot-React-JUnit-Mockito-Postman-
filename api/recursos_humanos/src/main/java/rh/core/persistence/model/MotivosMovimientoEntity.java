package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "motivos_movimiento")
@Setter
@Getter
public class MotivosMovimientoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_motivos_movimientos")
    private Integer idMotivosMovimientos;

    @Column(name = "tipo_motivo")
    private String tipoMotivo;

    @Column(name = "clave_tipo_movimiento")
    private String claveTipoMovimiento;

    @Column(name = "descripcion_tipo_movimiento")
    private String descripcionTipoMovimiento;

    @Column(name = "clave_motivo")
    private  String claveMotivo;

    @Column(name = "descripcion_motivo")
    private String descripcionMotivo;

    @Column(name = "documentacion")
    private String documentacion;
}

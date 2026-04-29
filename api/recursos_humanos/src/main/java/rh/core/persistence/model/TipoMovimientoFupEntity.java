package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "tipo_movimiento_fup")
public class TipoMovimientoFupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_movimiento_fup")
    private Integer idTipoMovimientoFup;

    @Column(name = "fup_id")
    private Long fupId;

    @Column(name = "tipo_movimiento")
    private String tipoMovimiento;

    @Column(name = "motivo_movimiento")
    private String motivoMovimiento;

    @Column(name = "codigo_plaza")
    private String codigoPlaza;

    @Column(name = "unidad")
    private Integer unidad;

    @Column(name = "subi")
    private Integer subi;

    @Column(name = "clave_federal")
    private String claveFederal;

    @Column(name = "horas")
    private Integer horas;

    @Column(name = "codigo")
    private String codigo;

    @Column(name = "desde")
    private String desde;

    @Column(name = "hasta")
    private String hasta;

}

package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "movimientos_fup")
public class MovimientosFupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimientos")
    private Long idMovimientos;

    @Column(name = "fup_id")
    private Long fupId;

    @Column(name = "tipo_movimiento_id")
    private String tipoMovimientoId;

    @Column(name = "clave_federal")
    private String claveFederal;

    @Column(name = "puesto")
    private String puesto;

    @Column(name = "cat")
    private String cat;

    @Column(name = "desde")
    private String desde;

    @Column(name = "hasta")
    private String hasta;

    @Column(name = "documentacion_anexa")
    private String documentacionAnexa;


}

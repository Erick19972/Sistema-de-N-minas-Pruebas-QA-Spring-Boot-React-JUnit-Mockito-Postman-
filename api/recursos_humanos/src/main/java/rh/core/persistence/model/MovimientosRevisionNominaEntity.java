package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "movimientos_revision_nomina")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MovimientosRevisionNominaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_empleado", referencedColumnName = "id_numero_empleado")
    private EmpleadoEntity empleado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plaza_nominas_id", referencedColumnName = "id")
    private NominaMotorPlazaEntity plaza;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_aplicacion_inicio")
    private Date fechaInicio;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_aplicacion_fin")
    private Date fechaFin;

    @Column(name="periodo_inicio_aplicacion")
    private Integer periodoInicioAplicacion;

    @Column(name="revisada")
    private Boolean revisada;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_movimiento_revision_id", referencedColumnName = "id")
    private TipoMovimientoRevisionNominaEntity tipo;

}

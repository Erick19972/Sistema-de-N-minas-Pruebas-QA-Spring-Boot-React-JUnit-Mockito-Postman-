package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "historico_plazas")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HistoricoPlazas {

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
    @Column(name = "fecha_inicio")
    private Date fechaInicio;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_fin")
    private Date fechaFin;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estatus_id", referencedColumnName = "id")
    private EstatusPlazaEntity estatus;

}

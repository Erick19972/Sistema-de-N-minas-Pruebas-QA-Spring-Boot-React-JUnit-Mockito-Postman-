package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;
import rh.api.sistema.configuracion.personas.Persona;

import java.util.Date;

@Data
@Entity
@Table(name = "tramite_empleado", schema = "public")
public class TramiteEmpleadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "estatus")
    private String estatus;

    @Column(name = "fecha_fin")
    @Temporal(TemporalType.DATE)
    private Date fechaFin;

    @Column(name = "fecha_inicio")
    @Temporal(TemporalType.DATE)
    private Date fechaInicio;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_empleado", referencedColumnName = "id_numero_empleado")
    private EmpleadoEntity idEmpleado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_tipo_tramite", referencedColumnName = "id")
    private TipoTramiteEntity tipoTramite;

    @Column(name = "plaza_nomina_id")
    private Long plazaNominaId;

    @Column(name = "plaza_capital_humano_id")
    private Long plazaCapitalHumanoId;

    @Column(name = "folio")
    private String folio;

    @Column(name = "con_orden")
    private boolean conOrden;

    @Column(name = "con_vacante")
    private boolean conVacante;

}

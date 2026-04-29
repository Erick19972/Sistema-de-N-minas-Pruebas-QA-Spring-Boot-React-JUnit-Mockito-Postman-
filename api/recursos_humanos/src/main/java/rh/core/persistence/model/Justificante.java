package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "justificante")
@Data
public class Justificante implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "empleado_id", nullable = false)
    private EmpleadoEntity empleado;

    @ManyToOne
    @JoinColumn(name = "tipo_justificante_id", nullable = false)
    private CatTipoJustificanteEntity tipoJustificante;

    @ManyToOne
    @JoinColumn(name = "documento_adicional_id")
    private DocumentosAdicionalesEmpleadoEntity documentoAdicional;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fin")
    private LocalTime horaFin;

    @Column(name = "motivo")
    private String motivo;

    @Column(name = "motivo_rechazo")
    private String motivoRechazo;

    @Column(name = "estatus", nullable = false)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    private EstatusJustificante estatus;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @ManyToOne
    @JoinColumn(name = "usuario_creador_id")
    private UsuarioRegistrado usuarioCreador;

    @ManyToOne
    @JoinColumn(name = "usuario_aprobador_id")
    private UsuarioRegistrado usuarioAprobador;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        estatus = EstatusJustificante.PENDIENTE;
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    public enum EstatusJustificante {
        PENDIENTE,
        APROBADO,
        RECHAZADO
    }
}
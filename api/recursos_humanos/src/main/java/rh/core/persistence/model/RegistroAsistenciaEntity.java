package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "registro_asistencia")
@Getter
@Setter
public class RegistroAsistenciaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_empleado", referencedColumnName = "id_numero_empleado", nullable = false)
    private EmpleadoEntity empleado;

    @Column(name = "numero_empleado")
    private String numeroEmpleado;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(name = "fecha")
    private LocalDate fecha;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fin")
    private LocalTime horaFin;

    @Column(name = "tipo_asistencia_id")
    private Integer tipoAsistenciaId;

    @Column(name = "tipo_registro")
    private String tipoRegistro;

    @Column(name = "motivo")
    private String motivo;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "tipo_registro_id")
    private Integer tipoRegistroId;
}
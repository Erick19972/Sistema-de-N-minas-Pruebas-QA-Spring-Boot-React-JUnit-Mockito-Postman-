package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "movimiento_empleado")
public class MovimientoEmpleadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "id_numero_empleado", nullable = false)
    private Integer idNumeroEmpleado;

    @Column(name = "id_tipo_movimiento", nullable = false)
    private Integer idTipoMovimiento;

    @Column(name = "fecha_aplicacion", nullable = false)
    private LocalDate fechaAplicacion;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado;

    @Column(name = "usuario_registro",  insertable = false, updatable = false)
    private Integer usuarioRegistro;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaRegistro;

    @Column(name = "usuario_actualiza",  insertable = false, updatable = false)
    private Integer usuarioActualiza;

    @CreationTimestamp
    @Column(name = "fecha_actualiza")
    private LocalDateTime fechaActualiza;
}

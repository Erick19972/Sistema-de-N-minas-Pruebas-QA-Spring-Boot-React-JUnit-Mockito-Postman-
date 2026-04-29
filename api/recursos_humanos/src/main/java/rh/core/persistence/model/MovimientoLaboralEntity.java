package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "movimientos_laborales")
public class MovimientoLaboralEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "id_tipo_movimiento")
    private Integer idTipoMovimiento;

    @Column(name = "fecha_registro", nullable = false, updatable = false, insertable = false)
    private LocalDate fechaRegistro;

    @Column(name = "id_usuario_registra")
    private Integer idUsuarioRegistra;

    @Column(name = "id_usuario_actualiza")
    private Integer idUsuarioActualiza;

    @Column(name = "motivo", nullable = false)
    private String motivo;

    @Column(name = "activo", nullable = false)
    private boolean activo;

}

package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "nomina_motor_tipo_tabulador", schema = "public")
public class NominaMotorTipoTabuladorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "tipo_id")
    private Integer tipoId;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "desde")
    private Integer desde;

    @Column(name = "hasta")
    private Integer hasta;

    @Column(name = "is_activo")
    private Boolean isActivo;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "fecha_carga", nullable = false)
    private LocalDateTime fechaCarga;

    @Column(name = "usuario_id_carga")
    private Integer usuarioIdCreacion;

    @Column(name = "is_aactual")
    private Boolean isActual;
}

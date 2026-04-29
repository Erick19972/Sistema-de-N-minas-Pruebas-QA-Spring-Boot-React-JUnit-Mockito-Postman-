package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "centros_trabajo_carga_job")
public class CentrosTrabajoCargaJobEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false, length = 36)
    private String id; // usa UUID.toString()

    @Column(name = "archivo", length = 255)
    private String archivo;

    @Column(name = "estado", length = 20) // PENDING, RUNNING, SUCCESS, FAILED
    private String estado;

    @Column(name = "mensaje", length = 1000)
    private String mensaje;

    @Column(name = "total_leidas")
    private Integer totalLeidas;

    @Column(name = "insertados")
    private Integer insertados;

    @Column(name = "actualizados")
    private Integer actualizados;

    @Column(name = "duplicados")
    private Integer duplicados;

    @Column(name = "con_error")
    private Integer conError;

    @Column(name = "inicio")
    private Instant inicio;

    @Column(name = "fin")
    private Instant fin;
}

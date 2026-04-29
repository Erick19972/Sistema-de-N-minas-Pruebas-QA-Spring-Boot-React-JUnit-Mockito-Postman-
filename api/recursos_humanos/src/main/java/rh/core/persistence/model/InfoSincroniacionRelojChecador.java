package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "info_sincronizacion_reloj_chacador")
public class InfoSincroniacionRelojChecador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "fecha_sincronizacion")
    private LocalDateTime fechaSincronizacion;

    @Column(name = "estatus")
    private String estatus;

    @Column(name = "numero_empleados_procesados")
    private Integer numeroEmpleadosProcesados;

    @Column(name = "tiempo_proceso")
    private Double tiempoProceso;

    @Column(name = "consulta", length = 200)
    private String consulta;

    @Column(name = "numero_registros_insertados")
    private Integer numeroRegistrosInsertados;

}

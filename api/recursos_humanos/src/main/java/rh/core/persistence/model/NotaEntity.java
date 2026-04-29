package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Date;

@Data
@Entity
@Table(name = "nota")
public class NotaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column
    private Integer idNumeroEmpleado;

    @Column(name="job_id")
    private String jobId;

    @Column(name = "tipo_nota_id")
    private Integer tipoNotaId;

    @Column(name = "tramite_empleado_id")
    private Integer tramiteEmpleadoId;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

    @Column(name = "usuario_creacion_id")
    private Integer usuarioCreacionId;

    @Column(name = "revisada")
    private Boolean revisada;

    @Column(name = "fecha_revision")
    private Date fechaRevision;

    @Column(name = "usuario_revision_id")
    private Integer usuarioRevisionId;
}

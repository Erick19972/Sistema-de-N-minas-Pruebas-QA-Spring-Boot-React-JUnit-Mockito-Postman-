package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "imagenes_sistema")
public class ImagenesSistemaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @CreationTimestamp
    @Column(name = "fecha_carga")
    private LocalDateTime fechaCarga;

    @Column(name = "usuario_id")
    private Integer usuarioId;

    @Column(name = "habilitado")
    private Boolean habilitado;

    @Column(name = "path")
    private String path;

    @Column(name = "tipo_uso_id")
    private Integer tipoUsoId;

    @Column(name = "titulo")
    private String titulo;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "es_link")
    private Boolean esLink;

    @Column(name = "url_link")
    private String urlLink;
}

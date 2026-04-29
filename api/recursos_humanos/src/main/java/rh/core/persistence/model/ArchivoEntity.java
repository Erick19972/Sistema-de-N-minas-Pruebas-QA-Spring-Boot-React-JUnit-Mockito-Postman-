package rh.core.persistence.model;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;


@Data
@Entity
@Table(name = "archivo")
public class ArchivoEntity {

    @Id
    @Column(name = "id_archivo")
    private UUID idArchivo;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "extension")
    private String extension;

    @Column(name = "media_type")
    private String mediaType;

    @Column(name = "md5")
    private String md5;

    @Column(name = "checksum")
    private Long checksum;

    @Column(name = "size")
    private Integer size;

    @Column(name = "ubicacion")
    private String ubicacion;

    @Column(name = "url")
    private String url;

    @Column(name = "temporal")
    private Boolean temporal;

    @Column(name = "marca_tiempo")
    private LocalDateTime marcaTiempo;

    @Column(name = "id_firma")
    private UUID idFirma;
}

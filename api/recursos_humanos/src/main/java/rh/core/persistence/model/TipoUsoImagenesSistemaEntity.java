package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "tipo_uso_imagenes_sistema")
public class TipoUsoImagenesSistemaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "uso_descripcion")
    private String usoDescripcion;

    @Column(name = "nombre_archivo")
    private String nombreArchivo;

    @Column(name = "alto")
    private Integer alto;

    @Column(name = "ancho")
    private Integer ancho;

    @Column(name = "nombre_pantalla")
    private String nombrePantalla;

    @Column(name = "nombre_seccion")
    private String nombreSeccion;
}

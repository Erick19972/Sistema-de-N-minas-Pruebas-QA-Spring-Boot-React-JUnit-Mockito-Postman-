package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "cfdi_emisores")
public class CfdiEmisoresEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") // Esta es la PK
    private Long id;

    @Column(name = "rfc")
    private String rfc;

    @Column(name = "razon_social")
    private String razonSocial;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

    @Column(name = "calle")
    private String calle;

    @Column(name = "no_interior")
    private String noInterior;

    @Column(name = "no_exterior")
    private String noExterior;

    @Column(name = "municipio")
    private String municipio;

    @Column(name = "estado")
    private String estado;

    @Column(name = "colonia")
    private String colonia;

    @Column(name = "localidad")
    private String localidad;

    @Column(name = "cp")
    private String cp;

    @Column(name = "pais")
    private String pais;

    @Column(name = "regimen")
    private String regimen;

    @Column(name = "activo")
    private Boolean activo;

}

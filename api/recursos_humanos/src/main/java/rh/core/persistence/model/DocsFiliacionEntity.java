package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "te_docs")
public class DocsFiliacionEntity {

    @Id
    @Column(name = "rfc")
    private String rfc;

    @Column(name = "ruta")
    private String ruta;

    @Column(name = "ine")
    private String ine;

    @Column(name = "cv")
    private String cv;

    @Column(name = "acta")
    private String acta;

    @Column(name = "curp")
    private String curp;

    @Column(name = "constancia")
    private String constancia;

    @Column(name = "nss")
    private String nss;

    @Column(name = "domicilio")
    private String domicilio;

    @Column(name = "estudios")
    private String estudios;

    @Column(name = "militar")
    private String militar;

    @Column(name = "banco")
    private String banco;

    @Column(name = "filiacion")
    private String filiacion;

    @Column(name = "orden_presentacion")
    private String ordenPresentacion;

    @Column(name = "nombramiento")
    private String nombramiento;

    @Column(name = "inicio_labores")
    private String inicioLabores;

    @Column(name = "estatus")
    private String estatus;

    @Column(name = "fup")
    private String fup;
}

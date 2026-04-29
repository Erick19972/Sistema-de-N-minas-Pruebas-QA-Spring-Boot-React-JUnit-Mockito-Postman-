package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "tabi_sp")
public class TabiSpEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Column(name = "modelo")
    private String modelo;

    @Column(name = "tipnom")
    private String tipnom;

    @Column(name = "cvefed")
    private String cvefed;

    @Column(name = "cate")
    private String cate;

    @Column(name = "catemp")
    private String catemp;

    @Column(name = "sueldosp")
    private Double sueldosp;

    @Column(name = "quin")
    private Double quin;

    @Column(name = "asig")
    private Double asig;

    @Column(name = "fort")
    private Double fort;

    @Column(name = "comp")
    private Double comp;

    @Column(name = "titu")
    private Double titu;

    @Column(name = "forcc")
    private Double forcc;

    @Column(name = "totgravsp")
    private Double totgravsp;

    @Column(name = "et")
    private Double et;

    @Column(name = "prev")
    private Double prev;

    @Column(name = "mate")
    private Double mate;

    @Column(name = "desp")
    private Double desp;

    @Column(name = "asid")
    private Double asid;

    @Column(name = "apoyo")
    private Double apoyo;

    @Column(name = "cpc")
    private Double cpc;

    @Column(name = "ctc")
    private Double ctc;

    @Column(name = "apoyo_d")
    private Double apoyoD;

    @Column(name = "cacyprod")
    private Double cacyprod;

    @Column(name = "totporsp")
    private Double totporsp;

    @Column(name = "issssp")
    private Double issssp;

    @Column(name = "sindsp")
    private Double sindps;

    @Column(name = "isptsp")
    private Double isptsp;

    @Column(name = "cresalsp")
    private Double cresalsp;

    @Column(name = "hrs")
    private Double hrs;

}

package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "tabe_sp")
public class TabeSpEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "cvefed")
    private String cveFed;

    @Column(name = "puesto")
    private String puesto;

    @Column(name = "cat")
    private String cat;

    @Column(name = "sueldo")
    private Double sueldo;

    @Column(name = "quin")
    private Double quin;

    @Column(name = "asig")
    private Double asig;

    @Column(name = "fort")
    private Double fort;

    @Column(name = "comp")
    private Double comp;

    @Column(name = "i2")
    private Double i2;

    @Column(name = "cap")
    private Double cap;

    @Column(name = "titu")
    private Double titu;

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

    @Column(name = "compgar")
    private Double compGar;

    @Column(name = "cpc_a")
    private Double cpcA;

    @Column(name = "r9")
    private Double r9;

    @Column(name = "u3")
    private Double u3;

    @Column(name = "comp_sup")
    private Double compSup;

    @Column(name = "totpersp")
    private Double totPersP;

    @Column(name = "totgravsp")
    private Double totGravSp;

    @Column(name = "issssp")
    private Double issSp;

    @Column(name = "sindsp")
    private Double sindSp;

    @Column(name = "isptsp")
    private Double isptSp;

    @Column(name = "hrs")
    private Integer hrs;

    @Column(name = "empleado_id")
    private Long empleadoId;

    @Column(name = "estatus")
    private Integer estatus;

    @Column(name = "plaza_presupuestal")
    private String plazaPresupuestal;
    
    @Column(name = "centro_trabajo_id")
    private Integer centroTrabajoId;

    @Column(name = "desde")
    private String desde;

    @Column(name = "hasta")
    private String hasta;

}

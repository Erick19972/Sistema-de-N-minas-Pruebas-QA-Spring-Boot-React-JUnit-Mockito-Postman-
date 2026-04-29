package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "estructura_organizacional")
public class EstructuraOrganizacionalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "categoria")
    private String categoria;

    @Column(name = "funcion")
    private String funcion;

    @Column(name = "personal")
    private String personal;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "1")
    private Integer uno;

    @Column(name = "2")
    private Integer dos;

    @Column(name = "3")
    private Integer tres;

    @Column(name = "4")
    private Integer cuatro;

    @Column(name = "5")
    private Integer cinco;

    @Column(name = "6")
    private Integer seis;

    @Column(name = "7")
    private Integer siete;

    @Column(name = "8")
    private Integer ocho;

    @Column(name = "9")
    private Integer nueve;

    @Column(name = "10")
    private Integer diez;

    @Column(name = "11")
    private Integer once;

    @Column(name = "12")
    private Integer doce;

    @Column(name = "13")
    private Integer trece;

    @Column(name = "14")
    private Integer catorce;

    @Column(name = "15")
    private Integer quince;

    @Column(name = "16")
    private Integer dieciseis;

    @Column(name = "17")
    private Integer diecisiete;

    @Column(name = "18")
    private Integer dieciocho;

    @Column(name = "19")
    private Integer diecinueve;

    @Column(name = "20")
    private Integer veinte;

}

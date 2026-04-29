package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "fup_plazas_nomina")
public class FupPlazasNomina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plaza_nomina_fup")
    private Long idPlazaNominaFup;

    @Column(name = "fup_id")
    private Long fupId;

    @Column(name="cvefed")
    private String claveFederal;

    @Column(name="puesto")
    private String puesto;

    @Column(name="categoria")
    private String categoria;

    @Column(name="nivel")
    private String nivel;

    @Column(name="horas")
    private String horas;

    @Column(name="desde")
    private String desde;

    @Column(name="hasta")
    private String hasta;

}

package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "tc_cct")
public class TcTccEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "clavecct")
    private String claveCct;

    @Column(name = "cct_almace")
    private String cctAlmace;

    @Column(name = "almace")
    private String Almace;

    @Column(name = "cct_serreg")
    private String cctSerreg;

    @Column(name = "serreg")
    private String serreg;

    @Column(name = "cct_sector")
    private String cctSector;

    @Column(name = "sector")
    private String sector;

    @Column(name = "cct_zona")
    private String cctZona;

    @Column(name = "zonaescola")
    private String zonaEscolar;

    @Column(name = "nombrect")
    private String nombreCt;

    @Column(name = "colonia")
    private String colonia;

    @Column(name = "localidad")
    private String localidad;

    @Column(name = "municipio")
    private String municipio;

    @Column(name = "codpost")
    private String codPostal;

    @Column(name = "status")
    private String estatus;

    
}

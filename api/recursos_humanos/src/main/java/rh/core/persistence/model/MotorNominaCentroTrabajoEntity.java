package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "nomina_motor_centros_de_trabajo")
public class MotorNominaCentroTrabajoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "clavecct")
    private String claveCct;

    @Column(name = "cct_almacen")
    private String cctAlmacen;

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

    @Column(name = "zon_escolar")
    private String zonaEscolar;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "tipo_centro_trabajo_id")
    private int tipoCctId;

    @Column(name = "colonia")
    private String colonia;

    @Column(name = "localidad")
    private String localidad;

    @Column(name = "municipio")
    private String municipio;

    @Column(name = "cod_postal")
    private String codPostal;

    @Column(name = "estatus")
    private String estatus;

    @Column(name = "habilitado")
    private String habilitado;
}

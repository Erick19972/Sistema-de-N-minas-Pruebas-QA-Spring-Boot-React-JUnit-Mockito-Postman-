package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Entity
@Table(name = "nomina_motor_plazas")
public class NominaMotorPlazaEntity {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /*@Column(name = "puesto_id")
    private Long puestoId;*/
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "puesto_id", referencedColumnName = "id")
    private NominaMotorCatPuestoEntity puesto;

    @Column(name = "plaza")
    private String plazaConcat;

    /*@Column(name = "clave_cct")
    private String claveCct;*/
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "clave_cct", referencedColumnName = "clavecct")
    private MotorNominaCentroTrabajoEntity centroTrabajo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_plaza_id", referencedColumnName = "id")
    private NominaMotorTipoPlaza tipoPlaza;


    @Column(name = "clave_presupuestal")
    private String clavePresupuestal;

    @Column(name = "con_plaza")
    private String conPlaza;

    @Column(name = "horas")
    private int horas;
    
    @Column(name = "categoria_puesto")
    private String categoriaPuesto;

    @Column(name = "sub_unidad")
    private String subUnidad;

    @Column(name = "codigo_pago")
    private String codigoPago;

    @Column(name = "unidad")
    private String unidad;

    @Column(name = "estatus_id")
    private Long estatusId;

    @Column(name = "dividir_plaza")
    private int dividirPlaza;

    @Column(name = "objetivo")
    private String objetivo;

    @Column(name = "proyecto")
    private String proyecto;

    @Column(name = "programa")
    private String programa;

    @Column(name = "sub_programa")
    private String subPrograma;

    @Column(name = "componente")
    private String componente;

    @Column(name = "actividad")
    private String actividad;

    @Column(name = "unid")
    private String unid;
    
    
}

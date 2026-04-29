package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Entity
@Table(name = "nomina_motor_capital_humano_plazas")
public class NominaMotorCapitalHumanoEntity {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cve_fed_id", referencedColumnName = "id")
    private MotorNominaClaveFederalCatEntity cvefed;

    @Column(name = "nivel_sueldo")
    private Integer nivelSueldo;
   
    @Column(name = "motivo")
    private String motivo;

    @Column(name = "numero")
    private String numero;

    @Column(name = "cod")
    private int cod;

    @Column(name = "horas")
    private int horas;

    @Column(name = "sub_unidad")
    private String subUnidad;

    @Column(name = "cons")
    private String cons;

    @Column(name = "unidad")
    private String unidad;

    @Column(name = "clave_presupuestal")
    private String clavePresupuestal;

    @Column(name = "estatus_id")
    private Long estatusId;
    
}

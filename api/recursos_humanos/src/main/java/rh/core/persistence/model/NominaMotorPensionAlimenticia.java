package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "nomina_motor_pension_alimenticia")
public class NominaMotorPensionAlimenticia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pension_alimenticia")
    private Integer idPensionAlimenticia;

    @Column(name = "empleado_id", nullable = false) // 👈 CORREGIDO
    private Integer empleadoId;

    @Column(name = "id_banco", nullable = false)
    private Integer idBanco;

    @Column(name = "id_persona_acreedor", nullable = false)
    private Integer idPersonaAcreedor;

    @Column(name = "cuenta_clabe", length = 18, nullable = false)
    private String cuentaClabe;

    @Column(name = "id_regla")
    private Integer idRegla;

    @Column(name = "numero_quincena_inicio")
    private Integer numeroQuincenaInicio;

    @Column(name = "numero_quincena_fin")
    private Integer numeroQuincenaFin;
}

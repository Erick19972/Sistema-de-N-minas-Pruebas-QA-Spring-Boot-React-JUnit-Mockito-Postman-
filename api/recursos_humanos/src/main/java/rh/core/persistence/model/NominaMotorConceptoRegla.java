package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "nomina_motor_concepto_regla")
public class NominaMotorConceptoRegla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "codigo_concepto")
    private String codigoConcepto;

    @Column(name = "contenido_regla")
    private String contenidoRegla;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "tipo_regla")
    private String tipoRegla;
}

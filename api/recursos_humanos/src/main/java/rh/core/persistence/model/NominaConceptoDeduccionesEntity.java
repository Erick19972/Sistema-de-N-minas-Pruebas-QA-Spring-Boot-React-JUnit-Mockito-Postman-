package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "nomina_concepto_deducciones")
public class NominaConceptoDeduccionesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    // revisar viabilidad de esta columna
    @Column(name = "empleado_id")
    private Integer empleadoId;

    @Column(name = "clave_tipo_deduccion")
    private String claveTipoDeduccion;

    @Column(name = "clave_interna")
    private String claveInterna;

    @Column(name = "concepto")
    private String concepto;

    @Column(name = "monto")
    private Double monto;

    @Column(name = "tipo_nomina_id")
    private Integer tipoNominaId;

    @Column(name = "tipo_calculo_id")
    private Integer tipoCalculoId;

}

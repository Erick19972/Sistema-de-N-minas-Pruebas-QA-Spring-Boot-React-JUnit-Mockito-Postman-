package rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;

@Entity
@Table(name = "nomina_motor_totales_conceptos",
indexes = {
    @Index(name = "idx_conceptos_totales_fk", columnList = "totales_nomina_id"),
    @Index(name = "idx_conceptos_job_id", columnList = "job_id")
})
@Data
public class NominaMotorTotalesConceptosEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "totales_nomina_id", nullable = false)
    private NominaMotorTotalesEntity totalesNomina;

    @Convert(converter = TipoConceptoConverter.class)
    @Column(name = "tipo_concepto", nullable = false, length = 1)
    private TipoConcepto tipoConcepto;

    @Column(name = "clave_estatal", nullable = false, length = 255)
    private String claveEstatal;

    @Column(name = "clave_federal", length = 255)
    private String claveFederal;

    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @Column(name = "monto", nullable = false, precision = 15, scale = 2)
    private BigDecimal monto;

    private Integer desde;

    private Integer hasta;

    @Column(name="visible_recibo")
    private Boolean visibleRecibo;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private NominaStatus status;

    @Column(name = "job_id")
    private String jobId;

    @Column(name="periodo_aplicacion")
    private Integer periodoAplicacion;

    @OneToMany(mappedBy = "concepto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<NominaMotorTotalesConceptosTrazaEntity> trazas = new ArrayList<>();
}

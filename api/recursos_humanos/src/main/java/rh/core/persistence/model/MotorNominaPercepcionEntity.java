package rh.core.persistence.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="nomina_motor_percepciones")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MotorNominaPercepcionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(name="codigo_estatal")
    private String codigoEstatal;
    @Column(name="codigo_federal")
    private String codigoFederal;
    @Column(name="descripcion")
    private String descripcion;
    @Column(name="tipo")
    private String tipo;
    @Column(name="periodicidad")
    private String periodicidad;
    @Column(name="grava_isr")
    private String gravaIsr;
    @Column(name="formula_description")
    @Size(max = 1500)
    private String formulaDescription;
    @Column(name="orden_ejecucion")
    private Integer ordenEjecucion;
    @Column(name="id_regla")
    private Long idRegla;
    @Column(name="es_piramidal")
    private Boolean esPiramidal;
    @Column(name="isr_exento")
    private Boolean isrExento;
    @Column(name="isr_gravable")
    private Boolean isrGravable;
    @Column(name="isr_parcial")
    private Boolean isrParcial;
    @Column(name="sdi_integra")
    private Boolean sdiIntegra;
    @Column(name="sdiNoIntegra")
    private Boolean sdi_no_integra;
    @Column(name="sdi_parcial")
    private Boolean sdiParcial;
    @Column(name="valor_parcial_isr")
    private String valorParcialIsr;
    @Column(name="valor_parcial_sdi")
    private String valorParcialSdi;
    @Column(name="tipo_tabla_isr")
    private Integer tipoTablaIsr;
    @Column(name="tipotabulador")
    private Integer tipoTabulador;
    @Column(name="valor_referencia_economica")
    private String valorReferenciaEconomica;
    @Column(name="isstezac")
    private Boolean isstezac;
    @Column(name="tipo_concepto")
    @Size(max = 1)
    private String tipoConcepto;
    @Column(name="tipoCalculo")
    private String tipoCalculo;
    @Column(name="montoOficio")
    private Double montoOficio;
    @Column(name="visibleRecibo")
    private Boolean visibleRecibo;
    @Column(name="descuentoTerceros")
    private Boolean descuentoTerceros;
    @Column(name="isr_personalizado")
    private Boolean isrPersonalizado;
    @Column(name="id_regla_isr_personalizado")
    private Long idReglaIsrPersonalizado;
    @Column(name="es_agrupado")
    private Boolean esAgrupado;
}

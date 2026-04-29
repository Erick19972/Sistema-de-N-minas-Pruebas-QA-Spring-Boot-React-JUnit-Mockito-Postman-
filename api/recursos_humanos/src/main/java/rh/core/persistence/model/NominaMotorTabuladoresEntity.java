package rh.core.persistence.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "nomina_motor_tabuladores")
public class NominaMotorTabuladoresEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /**
     * Agrupamos los campos de clave “compuesta” en TabuladorPK,
     * pero NO es la PK de la entidad (esa la maneja 'id').
     */
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "puestoId",      column = @Column(name = "puesto_id")),
            @AttributeOverride(name = "cveFedId",      column = @Column(name = "cve_fed_id")),
            @AttributeOverride(name = "categoriaId",   column = @Column(name = "categoria_id")),
            @AttributeOverride(name = "percepcionId",  column = @Column(name = "percepcion_id")),
            @AttributeOverride(name = "tipoTabuladorId", column = @Column(name = "tipo_tabulador_id"))
    })
    private TabuladorPK pk;

    @Column(name = "puesto_concat")
    private String puestoConcat;

    @Column(name = "ammount")
    private BigDecimal ammount;

    @Column(name = "tipo_nomina_id")
    private Integer tipoNominaId;

    @Column(name = "fecha_carga")
    private LocalDateTime fechaCarga;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "puesto_id", insertable = false, updatable = false)
    private MotorNominaPuestoCatEntity puesto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cve_fed_id", insertable = false, updatable = false)
    private MotorNominaClaveFederalCatEntity cveFed;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", insertable = false, updatable = false)
    private MotorNominaCategoriaCatEntity categoria;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "percepcion_id", insertable = false, updatable = false)
    private MotorNominaPercepcionEntity percepcion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_tabulador_id", insertable = false, updatable = false)
    private TipoTabuladorEntity tabulador;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tabulador_nombre_id")
    private NominaMotorTipoTabuladorEntity tabuladorNombre;
}

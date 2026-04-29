package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "nomina_motor_tabulador_base_con_plan")
public class NominaMotorTabuladorBaseConPlan {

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
            @AttributeOverride(name = "tipoTabuladorId", column = @Column(name = "tipo_tabulado_id"))
    })
    private TabuladorPK pk;

    @Column(name = "puesto_concat")
    private String puestoConcat;

    @Column(name = "ammount")
    private Double ammount;

    @Column(name = "tipo_nomina_id")
    private Integer tipoNominaId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "puesto_id",      insertable = false, updatable = false)
    private MotorNominaPuestoCatEntity puesto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cve_fed_id",     insertable = false, updatable = false)
    private MotorNominaClaveFederalCatEntity cveFed;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id",   insertable = false, updatable = false)
    private MotorNominaCategoriaCatEntity categoria;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "percepcion_id",  insertable = false, updatable = false)
    private MotorNominaPercepcionEntity percepcion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_tabulado_id", insertable = false, updatable = false)
    private TipoTabuladorEntity tabulador;
}

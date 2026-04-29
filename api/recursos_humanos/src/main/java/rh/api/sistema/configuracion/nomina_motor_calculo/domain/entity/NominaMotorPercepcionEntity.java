package rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
/**
 * Entidad JPA que representa la tabla {@code nomina_motor_percepciones}, la cual
 * almacena la configuración de percepciones en el motor de nómina.
 * <p>
 * Cada instancia contiene información sobre el código estatal y federal de la percepción,
 * su descripción, fórmula de cálculo, si grava ISR, periodicidad y tipo.
 * </p>
 */
@Data
@Entity
@Immutable
@Table(name = "nomina_motor_percepciones")
public class NominaMotorPercepcionEntity {

    /**
     * Identificador único de la percepción en la base de datos.
     * <p>
     * Se genera automáticamente con la estrategia {@link GenerationType#IDENTITY}.
     * </p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Código estatal que identifica de forma única a la percepción dentro del catálogo local.
     * <p>
     * Corresponde a la columna {@code codigo_estatal} y tiene longitud máxima de 255 caracteres.
     * </p>
     */
    @Column(name = "codigo_estatal", length = 255)
    private String codigoEstatal;

    /**
     * Código federal asociado a la percepción en el catálogo nacional.
     * <p>
     * Corresponde a la columna {@code codigo_federal} y tiene longitud máxima de 255 caracteres.
     * </p>
     */
    @Column(name = "codigo_federal", length = 255)
    private String codigoFederal;

    /**
     * Descripción breve de la percepción.
     * <p>
     * Corresponde a la columna {@code descripcion} y puede contener hasta 255 caracteres.
     * </p>
     */
    @Column(name = "descripcion", length = 255)
    private String descripcion;

  


           /**
     * Tipo o categoría de la percepción dentro del motor de nómina.
     * <p>
     * Puede indicar si es tabular, caso,  etc. Corresponde a la columna
     * {@code tipo} con longitud máxima de 255 caracteres.
     * </p>
     */
    @Column(name = "orden_ejecucion")
    private Integer ordenEjecucion;


    @Column(name = "id_regla")
    private Long idRegla;

    @Column(name="visibleRecibo")
    private Boolean visibleRecibo;

    @Column(name="isr_personalizado")
    private Boolean isrPersonalizado;

    @Column(name="id_regla_isr_personalizado")
    private Long idReglaIsrPersonalizado;
}

package rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoRegla;
/**
 * Entidad JPA que representa la tabla {@code nomina_motor_concepto_regla}, la cual
 * almacena la definición de reglas asociadas a cada concepto de nómina.
 * <p>
 * Cada registro contiene el código del concepto, una descripción opcional, el tipo
 * de regla (SpEL o Drools) y el contenido textual de la regla que posteriormente
 * será evaluada por el motor de nómina.
 * </p>
 */
@Data
@Entity
@Table(name = "nomina_motor_concepto_regla")
public class NominaMotorConceptoReglaEntity {

    /**
     * Identificador único de la regla en la base de datos.
     * <p>
     * Se genera automáticamente mediante la estrategia {@link GenerationType#IDENTITY}.
     * </p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;




    /**
     * Tipo de la regla, que indica el lenguaje o motor de evaluación.
     * <p>
     * Se mapea a la columna {@code tipo_regla} como {@link EnumType#STRING}, con
     * longitud máxima de 20 caracteres. Valores posibles:
     * <ul>
     *   <li>{@link TipoRegla#SPEL} – para reglas en formato SpEL.</li>
     *   <li>{@link TipoRegla#DROOLS} – para reglas en formato Drools (DRL).</li>
     * </ul>
     * </p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_regla", length = 20, nullable = false)
    private TipoRegla tipoRegla;

    /**
     * Contenido textual de la regla asociada al concepto.
     * <p>
     * Corresponde a la columna {@code contenido_regla} de tipo {@code TEXT}. Contiene
     * la lógica de la regla en formato SpEL o Drools según lo indique {@link #tipoRegla}.
     * No puede ser nulo.
     * </p>
     */
    @Column(name = "contenido_regla", columnDefinition = "TEXT",nullable = false)
    private String contenidoRegla;

    /**
     * Indica si la regla puede ser utilizada por múltiples conceptos de nómina.
     * <p>
     * Cuando es {@code true}, la regla no está limitada a un único concepto
     * sino que puede aplicarse de manera compartida en varios. 
     * </p>
     */
    @Column(name = "multi_concepto")
    private Boolean multiConcepto;
}

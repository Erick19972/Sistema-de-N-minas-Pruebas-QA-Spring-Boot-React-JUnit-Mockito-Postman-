package rh.api.sistema.configuracion.nomina_motor_calculo.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoCalculo;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConceptoPercepcion;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoReferenciaEconomica;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoRegla;

/**
 * Objeto de transferencia de datos (DTO) que representa un concepto de
 * percepción
 * o deducción en el contexto de nómina. Contiene información sobre el código
 * estatal,
 * descripción, importe y si es una percepción tabular.
 */
@Data
@AllArgsConstructor
public class ConceptoDTO implements Serializable {

        private static final long serialVersionUID = 1L;
        @JsonIgnore
        private Long id;

        /**
         * Código estatal del concepto. Corresponde al identificador único del concepto
         * en el catálogo de percepciones o deducciones.
         */
        private String codigoEstatal;
        
        /**
         * Código Federal del concepto. Corresponde al identificador único del concepto
         * en el catálogo de percepciones o deducciones.
         */
        private String codigoFederal;
        /**
         * Descripción breve del concepto.
         */
        private String descripcion;


        private BigDecimal monto;

        /**
         * Indica si el concepto es tabular. Un valor <code>true</code> significa que se
         * obtuvo directamente de un catálogo/tabulador y no requiere cálculo adicional.
         * Un valor <code>false</code> implica que el importe debe calcularse
         * dinámicamente.
         */
        @JsonIgnore
        private TipoConceptoPercepcion tipo;

        /**
         * El orden de ejecución  del concepto , dentro del proceso de nómina.
         * Valores menores se ejecutan antes que los mayores.
         */
        @JsonIgnore
        private Integer ordenEjecucion;

        /**
         * Tipo de cálculo del concepto: "monto fijo"  o "regla" (calculado).
         */
        @JsonIgnore
        private TipoCalculo tipoCalculo;

        /**
         * Contenido de la fórmula, ya sea una expresión SpEL o una regla Drools.
         */
        @JsonIgnore
        private String contenidoRegla;

        /**
         * Tipo de la fórmula: puede ser "SpEL" o "Drools", si tipoCalculo = "regla".
         */
        @JsonIgnore
        private TipoRegla tipoRegla;

        @JsonIgnore
        private Boolean isrExento;

        @JsonIgnore
        private Boolean piramidal;
    

        @JsonIgnore
        private Boolean isssteZac;

        @JsonIgnore
        private TipoConcepto tipoConcepto;

        private Integer desde;

        private Integer hasta;

        @JsonIgnore
        private TipoReferenciaEconomica tipoReferenciaEconomicaExenta;

        private BigDecimal valorReferenciaEconomicaExenta;

        @JsonIgnore
        private Boolean isrParcialmenteExento;

        @JsonIgnore
        private Boolean visibleRecibo;

        @JsonIgnore
        private Boolean desdeTabulador;

        @JsonIgnore
        private Boolean isrPersonalizado;

        @JsonIgnore
        private String contenidoReglaIsrPersonalizado;

        @JsonIgnore
        private TipoRegla tipoReglaIsrPersonalizado;

        @JsonIgnore
        private List<String> traces;

        public List<String> getTraces() {
                if (traces == null) {
                        traces = new ArrayList<>();
                }
                return traces;
        }

        public void setTraces(List<String> traces) {
                this.traces = (traces != null) ? traces : new ArrayList<>();
        }
}

package rh.core.persistence.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import jakarta.persistence.*;
import lombok.Data;

@Data // Esta anotación agrega getters y setters automáticamente
@Entity
@Table(name = "tipo_nomina_conceptos")
public class TipoNominaConceptoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tipo_nomina_id", nullable = false)
    private TipoNominaEntity tipoNomina;

    @ManyToOne
    @JoinColumn(name = "percepcion_id", nullable = false)
    private MotorNominaPercepcionEntity percepcionId;
}
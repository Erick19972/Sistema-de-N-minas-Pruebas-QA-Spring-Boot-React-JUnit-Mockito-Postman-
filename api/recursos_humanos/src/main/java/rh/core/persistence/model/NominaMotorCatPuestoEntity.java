package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "nomina_motor_cat_puesto")
public class NominaMotorCatPuestoEntity {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "puesto_id")
    private Integer puestoId;

    @Column(name = "clave_federal_id")
    private Integer claveFederalId;
    
    @Column(name = "categoria_id")
    private Integer categoriaId;

    @Column(name = "nivel")
    private String nivel;

    @Column(name = "modelo_id")
    private Integer modeloId;

    @Column(name = "tipo_nomina")
    private String tipoNomina;
}

package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "tc_municipios")
public class TipoCatalogoMunicipiosEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "m_id")
    private Long id;

    @Column(name = "m_nombre")
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "m_estado", referencedColumnName = "id")
    private TipoCatalogoEstadosEntity estado;

    

}

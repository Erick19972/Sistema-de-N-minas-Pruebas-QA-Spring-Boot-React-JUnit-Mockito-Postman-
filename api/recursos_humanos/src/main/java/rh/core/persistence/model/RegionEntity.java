package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "region")
public class RegionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "numero")
    private String numero;

    @Column(name = "direccion")
    private String  direccion;

    @Column(name = "oficinas_centrales_id")
    private Long oficinasCentralesId;

    @Column(name = "numero_region")
    private long numeroRegion;

}

package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@Table(name = "supervision")
@AllArgsConstructor
@NoArgsConstructor
public class SupervisionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String nombre;

//    @OneToMany
//    @JoinColumn(name = "region_id", referencedColumnName = "id")
//    private RegionEntity region;
    @Column(name = "region_id")
    private int idRegion;

}

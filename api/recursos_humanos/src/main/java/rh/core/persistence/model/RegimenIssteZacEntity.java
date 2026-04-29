package rh.core.persistence.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "regimen_issstezac")
public class RegimenIssteZacEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_issstezac")
    private Long id;

    @Column(name = "nombre")
    private String nombre;
}

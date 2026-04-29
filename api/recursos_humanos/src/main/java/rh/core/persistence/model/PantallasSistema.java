package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pantallas_systema")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PantallasSistema {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    @Column(name = "nombre_pantalla")
    private String nombrePantalla;
    @Column(name = "item_id")
    private Integer itemId;
    @Column(name = "parent_id")
    private Integer parentId;
    @Column(name="is_sub_pantalla")
    private boolean is_subPantalla;

}

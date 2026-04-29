package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "permisos_systema")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PermisosSistema {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pantalla_id", referencedColumnName = "id")
    private PantallasSistema pantalla;

    @Column(name="nombre_permiso")
    private String nombrePermiso;

    @Column(name="habilitado")
    private Boolean habilitado;
}

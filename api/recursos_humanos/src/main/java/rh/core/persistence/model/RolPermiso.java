package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rol_permisos")
@Getter
@Setter
@AllArgsConstructor
public class RolPermiso {

    @EmbeddedId
    private RolPermisoId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("rolSistema")
    @JoinColumn(name = "rol_id")
    private RolSistema rolSistema;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("permisosSistema")
    @JoinColumn(name = "permiso_id")
    private PermisosSistema permisosSistema;

    // Constructor vacío
    public RolPermiso() {}

    // Constructor útil para insertar
    public RolPermiso(RolSistema rol, PermisosSistema permiso) {
        this.rolSistema = rol;
        this.permisosSistema = permiso;
        this.id = new RolPermisoId(rol.getId(), permiso.getId());
    }

    // Getters y Setters
}

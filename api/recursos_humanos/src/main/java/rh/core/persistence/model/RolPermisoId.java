package rh.core.persistence.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class RolPermisoId implements Serializable {

    private Long rolSistema;
    private Long permisosSistema;

    public RolPermisoId() {}

    public RolPermisoId(Long rolSistema, Long permisosSistema) {
        this.rolSistema = rolSistema;
        this.permisosSistema = permisosSistema;
    }

    // Getters, Setters, equals() y hashCode()

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RolPermisoId)) return false;
        RolPermisoId that = (RolPermisoId) o;
        return Objects.equals(rolSistema, that.rolSistema) &&
                Objects.equals(permisosSistema, that.permisosSistema);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rolSistema, permisosSistema);
    }
}

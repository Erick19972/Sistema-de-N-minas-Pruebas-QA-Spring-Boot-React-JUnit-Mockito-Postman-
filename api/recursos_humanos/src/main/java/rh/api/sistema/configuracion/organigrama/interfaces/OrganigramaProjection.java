package rh.api.sistema.configuracion.organigrama.interfaces;

public interface OrganigramaProjection {
    Integer getPuestoId();
    Integer getPuestoSuperiorId();
    String getDescripcion();
    String getNombre();
    Boolean getTienePersonasACargo();
}

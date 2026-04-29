package rh.api.sistema.configuracion.catalogos.direcciones;

public interface ColoniaResponse {
    Long getId();
    String getNombre();
    String getTipoAsentamiento();
    String getCodigoPostal();
    String getLocalidad();
    Long getMunicipio();
    String getNombreMunicipio();
    Long getIdEstado();
    String getNombreEstado();
}
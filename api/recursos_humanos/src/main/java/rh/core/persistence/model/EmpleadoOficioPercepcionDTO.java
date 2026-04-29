package rh.core.persistence.model;

public interface EmpleadoOficioPercepcionDTO {

    Long getId();
    Double getMonto();
    String getOficio();
    Integer getEmpleadoId();
    Long getPercepcionId();
    Integer getTipoCalculo();
    String getNumOficio();
    Integer getDesde();
    Integer getHasta();
    String getNumeroEmpleado();
    String getRfc();
    String getNombre();
    String getPrimerApellido();
    String getSegundoApellido();
    String getCodigoEstatal();
    String getCodigoFederal();
    String getDescripcion();
}

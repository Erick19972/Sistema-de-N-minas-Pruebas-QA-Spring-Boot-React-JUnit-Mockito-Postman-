package rh.api.sistema.configuracion.fup.interfaces;

import java.util.Date;

public interface EmpleadoFupProjection {

    String getNombre();

    String getPrimerApellido();

    String getSegundoApellido();

    Long getNumeroEmpleado();

    String getRegion();

    String getTipoNomina();

    String getNumeroSeguroSocial();

    String getCentroDeTrabajo();

    String getCurp();

    String getSexo();
    Date getAntiguedad();
    String getNivelMaximoPreparacion();

}

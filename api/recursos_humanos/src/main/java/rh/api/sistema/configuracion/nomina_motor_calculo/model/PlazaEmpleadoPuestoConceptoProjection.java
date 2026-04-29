package rh.api.sistema.configuracion.nomina_motor_calculo.model;

import java.math.BigDecimal;

import rh.api.sistema.configuracion.plazas.interfaces.PlazaEmpleadoProjection;

/**
 * Proyección que extiende {@link PlazaEmpleadoProjection} para incluir
 * información adicional relacionada con la clave federal, categoría,
 * puesto y modelo de nómina de un empleado en el contexto de una plaza.
 * <p>
 * Se utiliza para recuperar de la base de datos únicamente los campos
 * necesarios, permitiendo optimizar consultas y evitar cargar entidades completas.
 * </p>
 */
public interface PlazaEmpleadoPuestoConceptoProjection extends PlazaEmpleadoProjection{

    String getNumeroEmpleado();
    Long getPlazaId();
    Long getEmpleadoId();
    Long getId() ;
    Long getPuestoId();
    String getPlazaConcat() ;
    String getClaveCct() ;
    String getClavePresupuestal() ;
    String getConPlaza() ;
    int getHoras() ;
    String getCategoriaPuesto() ;
    String getSubUnidad() ;
    String getCodigoPago();
    String getUnidad();
    String getDesde() ;
    String getHasta() ;
    Long getClaveFederalId();
    Long getCategoriaId();
    Long getCatPuestoId();
    Long getModeloId();

    String getRfc();
    String getNombre();
    String getPrimerApellido();
    String getSegundoApellido();
    String getEmail();
    String getTelefono();
    String getNss();
    String getCurp();
    String getDescPuesto();
    String getDescClaveFederal();
    String getDescCategoria();
    String getTipoModelo();
    String getTipoEmpleadoPlaza();
    Integer  getAnioServicio();
    BigDecimal getPorcentajeEmpleadoIssstezac();
    String getCuentaClabe();
    String getBanco();
    String getCodigoPostal();
    String getTipoEmpleado();
    String getRegion();
    String getHabilitado();
    String getZonaEscolar();
    String getCctZona();
    String getCctRegion();
    String getNombreModelo();
    String getSubNombreModelo();
}

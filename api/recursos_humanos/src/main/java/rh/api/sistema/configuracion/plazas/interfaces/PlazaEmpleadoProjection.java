package rh.api.sistema.configuracion.plazas.interfaces;


public interface PlazaEmpleadoProjection {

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
    String getRegion();
}
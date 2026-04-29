package rh.api.sistema.configuracion.fup.interfaces;

import java.time.LocalDate;
import java.util.Date;

public interface FullDataFUPProjection {

    Long getId();

    String getRfc();

    String getAsignacionPerciboReduccionConcepto();

    String getAsignacionPerciboReduccionImporte();

    Double getCompensacionPartida();

    Double getCompensacionTotal();

    Double getCompensacionImpuesto();

    Double getCompensacionTotalAPagar();

    String getCompensacionDesde();

    String getCompensacionHasta();

    String getObservaciones();

    LocalDate getFecha();

    String getMovimientoPuesto();

    String getMovimientoClaveFederal();

    String getMovimientoTipoMovimiento();

    String getMovimientoDesde();

    String getMovimientoHasta();

    String getMovimientoTipoMovimiento2();

    Integer getMovimientoMotivoMovimiento();

    String getCodigoPlaza();

    String getMovimientoDesde2();

    String getMovimientoHasta2();

    String getDescripcionPuestoOCategoria();

    String getNuevoCentroDeTrabajo();

    String getDatosRfc();

    String getDatosMotivo();

    String getDatosDesde();

    String getDatosHasta();

    String getRecursoDesde();

    String getRecursoHasta();

    Integer getStatus();

    Boolean getCumpleReglas();

    Integer getEmpleadoId();

    // Empleado

    String getNombre();

    String getPrimerApellido();

    String GetPrimerApellido();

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

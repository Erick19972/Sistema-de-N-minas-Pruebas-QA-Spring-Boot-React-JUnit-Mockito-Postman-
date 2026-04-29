package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rh.api.sistema.configuracion.fup.RequestFupEstatus;
import rh.api.sistema.configuracion.fup.interfaces.FupCortosProjection;
import rh.api.sistema.configuracion.fup.interfaces.FupDatosNombreProjection;
import rh.api.sistema.configuracion.fup.interfaces.FupDatosPlazaProjection;
import rh.api.sistema.configuracion.fup.interfaces.FupDatosRfcProjection;
import rh.core.persistence.model.FupEntity;

import java.util.List;
import java.util.Optional;

public interface FupRepository extends JpaRepository<FupEntity, Long> {

    @Modifying(clearAutomatically = true)
    @Query(value = "UPDATE public.fup "
            + "SET estatus = :#{#request.estatus} "
            + "WHERE fup.id = :#{#request.id}", nativeQuery = true)
    Integer actualizarEstatusFup(RequestFupEstatus request);

    @Query(value = "SELECT "
            + " f.id AS id, "
            + " f.fecha AS fecha, "
            + " f.estatus AS estatus, "
            + " tct.clave_ct AS claveCt "
            + " FROM "
            + " public.fup f "
            + " JOIN "
            + " public.empleado e ON e.id_numero_empleado = f.empleado_id "
            + " LEFT JOIN "
            + " public.empleado_asignacion ea ON ea.empleado_id = e.id_numero_empleado "
            + " LEFT JOIN "
            + " public.tipo_centro_trabajo tct ON tct.id_tipo_centro = ea.tipo_centro_trabajo_id ", nativeQuery = true)
    List<FupCortosProjection> findAllFupsCortos();

    @Query(value = "SELECT "
            + " f.movimiento_puesto AS movimientoPuesto, "
            + " f.movimiento_clave_federal AS movimientoClaveFederal, "
            + " f.movimiento_tipo_movimiento_id AS movimientoTipoMovimientoId, "
            + " f.cat AS cat, "
            + " f.empleado_id AS empleadoId "
            + " FROM "
            + " public.fup f "
            + " WHERE "
            + " f.id = :id ", nativeQuery = true)
    FupDatosPlazaProjection obtenerDatosPlaza(@Param("id") Long id);

    @Query(value = "SELECT "
            + " f.nombre AS nombre, "
            + " f.primer_apellido AS PrimerApellido, "
            + " f.segundo_apellido AS SegundoApellido, "
            + " e.filiacion_id AS filiacionId "
            + " FROM "
            + " public.fup f "
            + " JOIN "
            + " public.empleado e ON e.id_numero_empleado = f.empleado_id "
            + " WHERE "
            + " f.id = :id", nativeQuery = true)
    FupDatosNombreProjection obtenerDatosNombre(@Param("id") Long id);

    @Query(value = "SELECT "
            + " f.rfc AS rfc, "
            + " e.filiacion_id AS filiacionId "
            + " FROM "
            + " public.fup f "
            + " JOIN "
            + " public.empleado e ON e.id_numero_empleado = f.empleado_id "
            + " WHERE "
            + " f.id = :id", nativeQuery = true)
    FupDatosRfcProjection obtenerDatosRfc(@Param("id") Long id);

    @Query("SELECT f FROM FupEntity f WHERE f.rfc = :rfc")
    List<FupEntity> findByRfc(@Param("rfc") String rfc);

    @Query("SELECT f FROM FupEntity f WHERE f.rfc = :rfc and f.idTramiteEmpleado = :idTramiteEmpleado")
    Optional<List<FupEntity>> findByRfcAndIdTramiteEmpleado(@Param("rfc") String rfc, @Param("idTramiteEmpleado") Integer idTramiteEmpleado);

}
package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rh.api.sistema.configuracion.tramiteEmpleado.TramiteFiltroDTO;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.TramiteEmpleadoEntity;

import java.util.List;
import java.util.Optional;

public interface TramiteEmpleadoRepository extends JpaRepository<TramiteEmpleadoEntity, Integer> {

    // Buscar cualquier trámite relacionado a un empleado (no especializado en tipo)
    Optional<TramiteEmpleadoEntity> findOneByIdEmpleado(EmpleadoEntity empleado);
    Optional<TramiteEmpleadoEntity> findByFolio(String folio);

    @Query("SELECT te FROM TramiteEmpleadoEntity te WHERE te.idEmpleado.id = :empleadoId AND te.tipoTramite.id = 1")
    Optional<TramiteEmpleadoEntity> findFiliacionTramiteByEmpleado(@Param("empleadoId") Integer empleadoId);

    @Query(value =
            "SELECT " +
                    "  te.id              AS empleadoTramiteId, " +
                    "  te.id_tipo_tramite AS tipoTramiteId, " +
                    "  te.id_empleado AS idEmpleado, " +
                    "  te.folio           AS folio, " +
                    "  p.rfc              AS rfc, " +
                    "  CONCAT(p.nombre, ' ', p.primer_apellido, ' ', COALESCE(p.segundo_apellido, '')) AS nombre, " +
                    "  tt.nombre          AS tramite, " +
                    "  te.fecha_inicio    AS fechaInicio, " +
                    "  te.fecha_fin       AS fechaFin, " +
                    "  te.estatus         AS estatus, " +
                    "  te.con_orden       AS conOrden, " +
                    "  te.con_vacante     AS conVacante " +

                    "FROM tramite_empleado te " +
                    "LEFT JOIN tipo_tramite tt ON te.id_tipo_tramite = tt.id " +
                    "LEFT JOIN empleado e      ON te.id_empleado        = e.id_numero_empleado " +
                    "LEFT JOIN persona p       ON e.id_persona          = p.id_persona " +
                    "WHERE (CAST(:folio       AS text)    IS NULL OR te.folio            = :folio) " +
                    "  AND (CAST(:tipoTramite AS integer) IS NULL OR te.id_tipo_tramite  = :tipoTramite) " +
                    "  AND (CAST(:rfc         AS text)    IS NULL OR p.rfc LIKE CONCAT('%', :rfc, '%')) " +
                    "  AND (CAST(:nombre      AS text)    IS NULL OR CONCAT(p.nombre, ' ', p.primer_apellido) LIKE CONCAT('%', :nombre, '%')) " +
                    "  AND (CAST(:estatus     AS text)    IS NULL OR te.estatus          = :estatus) " +
                    " ORDER BY te.fecha_inicio DESC,  te.folio DESC ",
            nativeQuery = true)
    List<TramiteFiltroDTO> filtrarPorTodosLosCampos(
            @Param("folio")       String folio,
            @Param("tipoTramite") Integer tipoTramite,
            @Param("rfc")         String rfc,
            @Param("nombre")      String nombre,
            @Param("estatus")     String estatus
    );

    // Consulta personalizada para filtros por estatus y RFC
    @Query(value = "SELECT te.folio AS folio, p.rfc, p.nombre, tt.nombre AS tramite, te.fecha_inicio AS fechaInicio, te.fecha_fin AS fechaFin, te.estatus, te.con_orden AS conOrden, te.con_vacante AS conVacante"
            +
            "FROM tramite_empleado te " +
            "LEFT JOIN tipo_tramite tt ON te.id_tipo_tramite = tt.id " +
            "LEFT JOIN empleado e ON te.id_empleado = e.id_numero_empleado " +
            "LEFT JOIN tipo_tramite t ON te.id_tipo_tramite = t.id " +
            "LEFT JOIN persona p ON e.id_persona = p.id_persona " +
            "WHERE (:estatus IS NULL OR te.estatus = :estatus) " +
            "AND (:rfc IS NULL OR p.rfc LIKE CONCAT('%', :rfc, '%'))", nativeQuery = true)
    List<TramiteFiltroDTO> filtrarPorEstatusYRfc(@Param("estatus") String estatus, @Param("rfc") String rfc);

    @Query("SELECT te FROM TramiteEmpleadoEntity te WHERE te.idEmpleado.id = :empleadoId AND te.tipoTramite.id = :tipoTramiteId ORDER BY te.id DESC")
    List<Optional<TramiteEmpleadoEntity>> findByEmpleadoAndTipoTramite(@Param("empleadoId") Integer empleadoId, @Param("tipoTramiteId") Integer tipoTramiteId);

    @Query("SELECT te FROM TramiteEmpleadoEntity te WHERE te.idEmpleado.id = :empleadoId AND te.id = :tramiteEmpleadoId")
    Optional<TramiteEmpleadoEntity> findByEmpleadoAndTramiteEmpleadoId(@Param("empleadoId") Integer empleadoId, @Param("tramiteEmpleadoId") Integer tramiteEmpleadoId);
}

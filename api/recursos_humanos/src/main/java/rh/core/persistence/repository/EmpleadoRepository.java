package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.hibernate.query.spi.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // ← Import añadido
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rh.api.sistema.configuracion.empleado.dto.EmpleadoPlazaProjection;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.NominaMotorEmpladoPlazaFullInfoEntity;

public interface EmpleadoRepository
  extends
    JpaRepository<EmpleadoEntity, Integer>,
    JpaSpecificationExecutor<EmpleadoEntity> { // ← Extiende Specifications
  @Query(
    "SELECT e FROM EmpleadoEntity e WHERE e.filiacionId = :filiacionId AND e.persona.id = :persona_id"
  )
  Optional<EmpleadoEntity> findByfiliacionIdAndIdPersona(
    @Param("filiacionId") Integer idFiliacion,
    @Param("persona_id") Integer idPersona
  );

  Optional<EmpleadoEntity> findByCURP(String curp);

  Optional<EmpleadoEntity> findByNumeroEmpleado(String numeroEmpleado);

  List<EmpleadoEntity> findAllByNumeroEmpleado(String numeroEmpleado);

  List<EmpleadoEntity> findAllByNumeroEmpleadoIn(List<String> numerosEmpleados);

  @Query("SELECT e FROM EmpleadoEntity e ")
  Page<EmpleadoEntity> findByPage(Pageable pageable);

  //Optional<EmpleadoEntity> findByRfc(String rfc);

  @Query("SELECT e FROM EmpleadoEntity e WHERE e.persona.id = :persona_id")
  Optional<EmpleadoEntity> findByIdPersona(
    @Param("persona_id") Integer idPersona
  );

  @Query("SELECT e FROM EmpleadoEntity e WHERE e.persona.rfc = :rfc")
  Optional<EmpleadoEntity> findByRfc(@Param("rfc") String rfc);

  /*  @Query(value = "SELECT e.id_numero_empleado, e.cedula, e.anio_egreso, e.nivel_maximo_de_estudios_id, e.escuela_egreso, e.area, e.act_inact," +
            " e.email, e.telefono, e.nss, e.curp, e.genero_id, e.estado_civil_id, e.filiacion_id, e.folio_credencial, e.id_persona FROM empleado e"+
            " WHERE  " +
            " id_numero_empleado in (SELECT empleado_id from nomina_motor_empleado_plazas nmep where nmep.plaza_id = :plazaId and nmep.fecha_fin IS NULL)", nativeQuery = true) 
            Optional<List<EmpleadoEntity>> getEmpleadosByPlazaId(@Param("plazaId") Long plazaId);
            */

  @Query(
    value = """
             SELECT
             e.id_numero_empleado AS idNumeroEmpleado,
             e.cedula,
             e.anio_egreso AS anioEgreso,
             e.nivel_maximo_de_estudios_id AS nivelMaximoDeEstudiosId,
             e.escuela_egreso AS escuelaEgreso,
             e.area,
             e.act_inact AS actInact,
             e.email,
             e.telefono,
             e.nss AS NSS,
             e.curp AS CURP,
             ge.tipo AS genero,
             edo.descripcion AS estadoCivil,
             e.filiacion_id AS filiacionId,
             e.folio_credencial AS folioCredencial,
             pr.nombre,
             pr.rfc,
             pr.primer_apellido AS primerApellido,
             pr.segundo_apellido AS segundoApellido,
             emmp.fecha_inicio AS desde,
             emmp.fecha_fin AS hasta,
             e.tipo_nomina AS tipoNomina,
             e.numero_empleado as numeroEmpleado

     FROM
         public.empleado e
         INNER JOIN nomina_motor_empleado_plazas emmp ON e.id_numero_empleado = emmp.empleado_id
         INNER JOIN persona pr ON e.id_persona = pr.id_persona
         LEFT JOIN genero ge ON e.genero_id = ge.id
         LEFT JOIN estado_civil edo ON e.estado_civil_id = edo.id
     WHERE
         emmp.plaza_id  = :idPlaza AND emmp.fecha_fin IS NULL
    """,
    nativeQuery = true
  )
  List<EmpleadoPlazaProjection> getEmpleadoPlazaByIdPlaza(
    @Param("idPlaza") Long idPlaza
  );

  @Query(
    value = """
             SELECT
             e.id_numero_empleado AS idNumeroEmpleado,
             e.cedula,
             e.anio_egreso AS anioEgreso,
             e.nivel_maximo_de_estudios_id AS nivelMaximoDeEstudiosId,
             e.escuela_egreso AS escuelaEgreso,
             e.area,
             e.act_inact AS actInact,
             e.email,
             e.telefono,
             e.nss AS NSS,
             e.curp AS CURP,
             ge.tipo AS genero,
             edo.descripcion AS estadoCivil,
             e.filiacion_id AS filiacionId,
             e.folio_credencial AS folioCredencial,
             pr.nombre,
             pr.rfc,
             pr.primer_apellido AS primerApellido,
             pr.segundo_apellido AS segundoApellido,
             emmp.fecha_inicio AS desde,
             emmp.fecha_fin AS hasta,
             e.tipo_nomina AS tipoNomina,
             e.numero_empleado as numeroEmpleado

     FROM
         public.empleado e
         INNER JOIN nomina_motor_empleado_capital_humano_plazas emmp ON e.id_numero_empleado = emmp.empleado_id
         INNER JOIN persona pr ON e.id_persona = pr.id_persona
         LEFT JOIN genero ge ON e.genero_id = ge.id
         LEFT JOIN estado_civil edo ON e.estado_civil_id = edo.id
     WHERE
         emmp.capital_humano_id  = :idPlaza AND emmp.fecha_fin IS NULL
    """,
    nativeQuery = true
  )
  List<EmpleadoPlazaProjection> getEmpleadoCapHumanPlazaByIdPlaza(
    @Param("idPlaza") Long idPlaza
  );

  /*  @Query(value = "SELECT e.id_numero_empleado, e.cedula, e.anio_egreso, e.nivel_maximo_de_estudios_id, e.escuela_egreso, e.area, e.act_inact," +
            " e.email, e.telefono, e.nss, e.curp, e.genero_id, e.estado_civil_id, e.filiacion_id, e.folio_credencial, e.id_persona FROM empleado e"+
            " WHERE  " +
            " id_numero_empleado IN (select empleado_id from nomina_motor_empleado_plazas nmep where nmep.plaza_id = :plazaId and nmep.fecha_fin IS NOT NULL)" , nativeQuery = true)
        Optional<List<EmpleadoEntity>> getEmpleadosHistoricoByPlazaId(@Param("plazaId") Long plazaId);
        */

  @Query(
    value = """
             SELECT
             e.id_numero_empleado AS idNumeroEmpleado,
             e.cedula,
             e.anio_egreso AS anioEgreso,
             e.nivel_maximo_de_estudios_id AS nivelMaximoDeEstudiosId,
             e.escuela_egreso AS escuelaEgreso,
             e.area,
             e.act_inact AS actInact,
             e.email,
             e.telefono,
             e.nss AS NSS,
             e.curp AS CURP,
             ge.tipo AS genero,
             edo.descripcion AS estadoCivil,
             e.filiacion_id AS filiacionId,
             e.folio_credencial AS folioCredencial,
             pr.nombre,
             pr.rfc,
             pr.primer_apellido AS primerApellido,
             pr.segundo_apellido AS segundoApellido,
             emmp.fecha_inicio AS desde,
             emmp.fecha_fin AS hasta,
             e.numero_empleado as numeroEmpleado

     FROM
         public.empleado e
         INNER JOIN nomina_motor_empleado_plazas emmp ON e.id_numero_empleado = emmp.empleado_id
         INNER JOIN persona pr ON e.id_persona = pr.id_persona
         LEFT JOIN genero ge ON e.genero_id = ge.id
         LEFT JOIN estado_civil edo ON e.estado_civil_id = edo.id
     WHERE
         emmp.plaza_id  = :idPlaza AND emmp.fecha_fin IS NOT NULL
    """,
    nativeQuery = true
  )
  List<EmpleadoPlazaProjection> getEmpleadosHistoricoPlazaByIdPlaza(
    @Param("idPlaza") Long idPlaza
  );

  @Query(
    value = """
             SELECT
             e.id_numero_empleado AS idNumeroEmpleado,
             e.cedula,
             e.anio_egreso AS anioEgreso,
             e.nivel_maximo_de_estudios_id AS nivelMaximoDeEstudiosId,
             e.escuela_egreso AS escuelaEgreso,
             e.area,
             e.act_inact AS actInact,
             e.email,
             e.telefono,
             e.nss AS NSS,
             e.curp AS CURP,
             ge.tipo AS genero,
             edo.descripcion AS estadoCivil,
             e.filiacion_id AS filiacionId,
             e.folio_credencial AS folioCredencial,
             pr.nombre,
             pr.rfc,
             pr.primer_apellido AS primerApellido,
             pr.segundo_apellido AS segundoApellido,
             emmp.fecha_inicio AS desde,
             emmp.fecha_fin AS hasta,
             e.numero_empleado as numeroEmpleado

     FROM
         public.empleado e
         INNER JOIN nomina_motor_empleado_capital_humano_plazas emmp ON e.id_numero_empleado = emmp.empleado_id
         INNER JOIN persona pr ON e.id_persona = pr.id_persona
         LEFT JOIN genero ge ON e.genero_id = ge.id
         LEFT JOIN estado_civil edo ON e.estado_civil_id = edo.id
     WHERE
         emmp.capital_humano_id  = :idPlaza AND emmp.fecha_fin IS NOT NULL
    """,
    nativeQuery = true
  )
  List<EmpleadoPlazaProjection> getEmpleadosHistoricoCapHumanoByIdPlaza(
    @Param("idPlaza") Long idPlaza
  );

  @Query(
    value = """
    select ep.*
    from
    	empleado e,
    	nomina_motor_empleado_plazas ep,
    	tc_cct tc
    where
    	e.id_numero_empleado = ep.empleado_id and
    	ep.centro_trabajo_id = tc.id and
    	ep.fecha_fin is null and
    	( :centroTrabajo IS NULL OR tc.clavecct = :centroTrabajo)
    """,
    nativeQuery = true
  )
  List<NominaMotorEmpladoPlazaFullInfoEntity> getEmpleadosPorCentroTrabajo(
    @Param("centroTrabajo") String centroTrabajo
  );

  @Query(
    value = """
        SELECT DISTINCT e.id_numero_empleado
        FROM empleado e
        JOIN nomina_motor_empleado_plazas ep
          ON e.id_numero_empleado = ep.empleado_id
        JOIN tc_cct tc
          ON ep.centro_trabajo_id = tc.id
        WHERE ep.fecha_fin IS NULL
          AND (:claveCct IS NULL OR tc.clavecct = :claveCct)
    """,
    nativeQuery = true
  )
  List<Integer> findEmpleadoIdsByCentroTrabajo(
    @Param("claveCct") String claveCct
  );

  interface IdCctRow {
    Integer getId();
    String getCct();
  }

  @Query(
    value = """
        SELECT e.id_numero_empleado AS id,
               string_agg(DISTINCT tc.clavecct, ',') AS cct
        FROM empleado e
        JOIN nomina_motor_empleado_plazas ep
          ON ep.empleado_id = e.id_numero_empleado
         AND ep.fecha_fin IS NULL
        JOIN tc_cct tc
          ON tc.id = ep.centro_trabajo_id
        WHERE e.id_numero_empleado IN (:ids)
        GROUP BY e.id_numero_empleado
    """,
    nativeQuery = true
  )
  List<IdCctRow> findCctByEmpleadoIds(@Param("ids") List<Integer> ids);

  interface IdTipoRegistroRow {
    Integer getId();
    String getTipo();
  }

  @Query(
    value = """
        SELECT DISTINCT ON (ra.id_empleado)
               ra.id_empleado AS id,
               ra.tipo_registro AS tipo
        FROM registro_asistencia ra
        WHERE ra.id_empleado IN (:ids)
        ORDER BY ra.id_empleado, ra.fecha DESC NULLS LAST, ra.hora_inicio DESC NULLS LAST, ra.id DESC
    """,
    nativeQuery = true
  )
  List<IdTipoRegistroRow> findUltimoTipoRegistroByEmpleadoIds(
    @Param("ids") List<Integer> ids
  );

  Optional<EmpleadoEntity> findByHikVisionPersonId(Integer hikVisionPersonId);
}

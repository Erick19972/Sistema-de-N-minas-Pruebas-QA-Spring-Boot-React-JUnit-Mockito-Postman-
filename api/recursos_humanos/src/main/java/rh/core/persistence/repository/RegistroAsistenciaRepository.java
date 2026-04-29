package rh.core.persistence.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import rh.core.persistence.model.RegistroAsistenciaEntity;

public interface RegistroAsistenciaRepository
  extends
    JpaRepository<RegistroAsistenciaEntity, Integer>,
    JpaSpecificationExecutor<RegistroAsistenciaEntity> {
  List<RegistroAsistenciaEntity> findByEmpleado_IdNumeroEmpleado(
    Integer idEmpleado
  );

  @Query(
    value = """
    SELECT DISTINCT ra.* 
    FROM registro_asistencia ra
    LEFT JOIN empleado e  ON e.id_numero_empleado = ra.id_empleado   
    LEFT JOIN persona  p  ON p.id_persona = e.id_persona            
    LEFT JOIN nomina_motor_empleado_plazas ep                        
         ON ep.empleado_id = e.id_numero_empleado
        AND ep.fecha_fin IS NULL
    LEFT JOIN nomina_motor_centros_de_trabajo ct ON ct.id = ep.centro_trabajo_id 
    WHERE (:rfc IS NULL OR p.rfc ILIKE ('%' || :rfc || '%') )
      AND (
            :tipoAsistenciaId IS NULL
         OR ra.tipo_asistencia_id = CAST(:tipoAsistenciaId AS INTEGER)
      )
      AND (
            :nombreEmpleado IS NULL
         OR (
                (p.nombre || ' ' || p.primer_apellido || ' ' || COALESCE(p.segundo_apellido, ''))
                    ILIKE ('%' || :nombreEmpleado || '%')
             OR p.nombre ILIKE ('%' || :nombreEmpleado || '%')
             OR p.primer_apellido ILIKE ('%' || :nombreEmpleado || '%')
             OR COALESCE(p.segundo_apellido, '') ILIKE ('%' || :nombreEmpleado || '%')
         )
      )
      AND COALESCE(ra.fecha_inicio, ra.fecha_fin) >= COALESCE(CAST(:desde AS DATE), COALESCE(ra.fecha_inicio, ra.fecha_fin))
      AND COALESCE(ra.fecha_fin,   ra.fecha_inicio) <= COALESCE(CAST(:hasta AS DATE), COALESCE(ra.fecha_fin,   ra.fecha_inicio))
      AND (
            :centroTrabajo IS NULL
         OR UPPER(TRIM(ct.clavecct)) = UPPER(TRIM(:centroTrabajo))
      )
    ORDER BY ra.id DESC
    """,
    countQuery = """
    SELECT COUNT(DISTINCT ra.id)  -- <-- AÑADIR DISTINCT
    FROM registro_asistencia ra
    LEFT JOIN empleado e  ON e.id_numero_empleado = ra.id_empleado   
    LEFT JOIN persona  p  ON p.id_persona = e.id_persona             
    LEFT JOIN nomina_motor_empleado_plazas ep                       
         ON ep.empleado_id = e.id_numero_empleado
        AND ep.fecha_fin IS NULL                            -- plaza vigente hoy
    LEFT JOIN nomina_motor_centros_de_trabajo ct ON ct.id = ep.centro_trabajo_id 
    WHERE (
            :rfc IS NULL
         OR p.rfc ILIKE ('%' || :rfc || '%')
    )
      AND (
            :tipoAsistenciaId IS NULL
         OR ra.tipo_asistencia_id = CAST(:tipoAsistenciaId AS INTEGER)
      )
      AND (
            :nombreEmpleado IS NULL
         OR (
                (p.nombre || ' ' || p.primer_apellido || ' ' || COALESCE(p.segundo_apellido, ''))
                    ILIKE ('%' || :nombreEmpleado || '%')
             OR p.nombre ILIKE ('%' || :nombreEmpleado || '%')
             OR p.primer_apellido ILIKE ('%' || :nombreEmpleado || '%')
             OR COALESCE(p.segundo_apellido, '') ILIKE ('%' || :nombreEmpleado || '%')
         )
      )
      AND COALESCE(ra.fecha_inicio, ra.fecha_fin) >= COALESCE(CAST(:desde AS DATE), COALESCE(ra.fecha_inicio, ra.fecha_fin))
      AND COALESCE(ra.fecha_fin,   ra.fecha_inicio) <= COALESCE(CAST(:hasta AS DATE), COALESCE(ra.fecha_fin,   ra.fecha_inicio))
      AND (
            :centroTrabajo IS NULL
         OR UPPER(TRIM(ct.clavecct)) = UPPER(TRIM(:centroTrabajo))
      )
    """,
    nativeQuery = true
  )
  Page<RegistroAsistenciaEntity> findByFiltrosNative(
    @Param("rfc") String rfc,
    @Param("tipoAsistenciaId") Integer tipoAsistenciaId,
    @Param("nombreEmpleado") String nombreEmpleado,
    @Param("desde") LocalDate desde,
    @Param("hasta") LocalDate hasta,
    @Param("centroTrabajo") String centroTrabajo,
    Pageable pageable
  );

  @Query(
    value = """
    SELECT DISTINCT ra.*                                  -- ← evita duplicados por join con plazas/CCT
    FROM registro_asistencia ra
    LEFT JOIN empleado e  ON e.id_numero_empleado = ra.id_empleado
    LEFT JOIN persona  p  ON p.id_persona = e.id_persona
    LEFT JOIN nomina_motor_empleado_plazas ep
         ON ep.empleado_id = e.id_numero_empleado
        AND ep.fecha_fin IS NULL                          -- plaza vigente
    LEFT JOIN nomina_motor_centros_de_trabajo ct ON ct.id = ep.centro_trabajo_id
    WHERE (:rfc IS NULL OR p.rfc ILIKE ('%' || :rfc || '%') )
      AND (:tipoAsistenciaId IS NULL OR ra.tipo_asistencia_id = CAST(:tipoAsistenciaId AS INTEGER))
      AND (
            :nombreEmpleado IS NULL
         OR (
                (p.nombre || ' ' || p.primer_apellido || ' ' || COALESCE(p.segundo_apellido, ''))
                    ILIKE ('%' || :nombreEmpleado || '%')
             OR p.nombre ILIKE ('%' || :nombreEmpleado || '%')
             OR p.primer_apellido ILIKE ('%' || :nombreEmpleado || '%')
             OR COALESCE(p.segundo_apellido, '') ILIKE ('%' || :nombreEmpleado || '%')
         )
      )
      -- rango de fechas inclusivo usando fecha_inicio/fecha_fin
      AND COALESCE(ra.fecha_inicio, ra.fecha_fin) >= COALESCE(CAST(:desde AS DATE), COALESCE(ra.fecha_inicio, ra.fecha_fin))
      AND COALESCE(ra.fecha_fin,   ra.fecha_inicio) <= COALESCE(CAST(:hasta AS DATE), COALESCE(ra.fecha_fin,   ra.fecha_inicio))
      -- filtro CCT
      AND (:centroTrabajo IS NULL OR UPPER(TRIM(ct.clavecct)) = UPPER(TRIM(:centroTrabajo)))
      -- NUEVO: filtro por número de empleado (toma ra.numero_empleado o, si viene null, e.numero_empleado)
       AND (
      :numEmpleado IS NULL
      OR COALESCE(ra.numero_empleado, e.numero_empleado) ILIKE ('%' || :numEmpleado || '%')
      )
      -- NUEVO: filtro por tipo_registro (varchar)
      AND (:tipoRegistro IS NULL OR ra.tipo_registro ILIKE ('%' || :tipoRegistro || '%'))
    ORDER BY ra.id DESC
    """,
    countQuery = """
    SELECT COUNT(DISTINCT ra.id)                          -- ← contar sin duplicar
    FROM registro_asistencia ra
    LEFT JOIN empleado e  ON e.id_numero_empleado = ra.id_empleado
    LEFT JOIN persona  p  ON p.id_persona = e.id_persona
    LEFT JOIN nomina_motor_empleado_plazas ep
         ON ep.empleado_id = e.id_numero_empleado
        AND ep.fecha_fin IS NULL
    LEFT JOIN nomina_motor_centros_de_trabajo ct ON ct.id = ep.centro_trabajo_id
    WHERE (:rfc IS NULL OR p.rfc ILIKE ('%' || :rfc || '%') )
      AND (:tipoAsistenciaId IS NULL OR ra.tipo_asistencia_id = CAST(:tipoAsistenciaId AS INTEGER))
      AND (
            :nombreEmpleado IS NULL
         OR (
                (p.nombre || ' ' || p.primer_apellido || ' ' || COALESCE(p.segundo_apellido, ''))
                    ILIKE ('%' || :nombreEmpleado || '%')
             OR p.nombre ILIKE ('%' || :nombreEmpleado || '%')
             OR p.primer_apellido ILIKE ('%' || :nombreEmpleado || '%')
             OR COALESCE(p.segundo_apellido, '') ILIKE ('%' || :nombreEmpleado || '%')
         )
      )
      AND COALESCE(ra.fecha_inicio, ra.fecha_fin) >= COALESCE(CAST(:desde AS DATE), COALESCE(ra.fecha_inicio, ra.fecha_fin))
      AND COALESCE(ra.fecha_fin,   ra.fecha_inicio) <= COALESCE(CAST(:hasta AS DATE), COALESCE(ra.fecha_fin,   ra.fecha_inicio))
      AND (:centroTrabajo IS NULL OR UPPER(TRIM(ct.clavecct)) = UPPER(TRIM(:centroTrabajo)))
      AND (
            :numEmpleado IS NULL
         OR ra.numero_empleado ILIKE ('%' || :numEmpleado || '%')
         OR e.numero_empleado  ILIKE ('%' || :numEmpleado || '%')
      )
      AND (:tipoRegistro IS NULL OR ra.tipo_registro ILIKE ('%' || :tipoRegistro || '%'))
    """,
    nativeQuery = true
  )
  Page<RegistroAsistenciaEntity> findByFiltrosNative(
    @Param("rfc") String rfc,
    @Param("tipoAsistenciaId") Integer tipoAsistenciaId,
    @Param("nombreEmpleado") String nombreEmpleado,
    @Param("desde") LocalDate desde,
    @Param("hasta") LocalDate hasta,
    @Param("centroTrabajo") String centroTrabajo,
    @Param("numEmpleado") String numEmpleado, // ← NUEVO
    @Param("tipoRegistro") String tipoRegistro, // ← NUEVO
    Pageable pageable
  );

  // Compara por identidad lógica del registro: empleado (número), fechas, tipo y horas (pueden ser null)
  boolean existsByNumeroEmpleadoAndFechaInicioAndFechaFinAndTipoAsistenciaIdAndHoraInicioAndHoraFin(
    String numeroEmpleado,
    LocalDate fechaInicio,
    LocalDate fechaFin,
    Integer tipoAsistenciaId,
    LocalTime horaInicio,
    LocalTime horaFin
  );

  // Ejemplo de métodos útiles (ajústalos a tu entidad/campos reales)
  boolean existsByNumeroEmpleadoAndFechaInicio(String numeroEmpleado, LocalDate fechaInicio);
  boolean existsByNumeroEmpleadoAndFechaFin(String numeroEmpleado, LocalDate fechaFin);

  // Opcional: método combinado por @Query (si prefieres una sola llamada)
  @Query("""
       SELECT CASE WHEN COUNT(r)>0 THEN TRUE ELSE FALSE END
       FROM RegistroAsistenciaEntity r
       WHERE r.numeroEmpleado = :numeroEmpleado
         AND (r.fechaInicio = :dia OR r.fechaFin = :dia)
       """)
  boolean existsAnyByNumeroEmpleadoAndDia(@Param("numeroEmpleado") String numeroEmpleado,
                                          @Param("dia") LocalDate dia);

}

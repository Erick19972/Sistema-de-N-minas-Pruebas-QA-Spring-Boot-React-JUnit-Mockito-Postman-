package rh.core.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rh.core.persistence.model.EmpleadoEntity;

import java.util.List;

public interface ProcesoNominaRepository extends JpaRepository<EmpleadoEntity, Integer> {

    @Query(value = """
        SELECT
          e.id_numero_empleado      AS idRegistroEmpleado,
          e.numero_empleado         AS numeroEmpleado,
          p.rfc                     AS rfc,
          p.nombre                  AS nombre,
          p.primer_apellido         AS primerApellido,
          p.segundo_apellido        AS segundoApellido,
          e.curp                    AS curp,
          ct.clavecct               AS claveCct,
          ct.nombre                 AS centroTrabajo,
          ct.serreg                 AS region,
          ct.cct_serreg             AS centroTrabajoRegion,
          ct.cct_zona               AS claveZona,
          ct.zon_escolar            AS zona_escolar,
          pl.id                      AS plazaId,
          pl.clave_presupuestal     AS plazaPresupuestal,
          fc.cvefed                 AS claveFederal,
          pc.puesto_name            AS puesto,
          cc.categoria_name         AS categoria,
          cpp.modelo_id             AS modeloId,
          cpp.tipo_nomina           AS tipoNomina,
          cpp.tipo_modelo           AS tipotipoModelo,
          m.nombre                  AS modeloNombre,
          m.sub_nombre              AS modeloSubNombre,
          pl.codigo_pago            AS codigoPago,
          pl.unidad                 AS unidad,
          pl.sub_unidad             AS subUnidad,
          pl.horas                  AS horas,
          pl.actividad              AS actividad,
          pl.componente             AS componente,
          pl.objetivo               AS objetivo,
          pl.programa               AS programa,
          pl.proyecto               AS proyecto,
          pl.sub_programa           AS subPrograma,
          pl.unid                   AS unid
        FROM empleado e
        JOIN persona p
          ON e.id_persona = p.id_persona
        JOIN nomina_motor_empleado_plazas empPl
          ON empPl.empleado_id = e.id_numero_empleado
        JOIN nomina_motor_plazas pl
          ON empPl.plaza_id = pl.id
        JOIN nomina_motor_centros_de_trabajo ct
          ON pl.clave_cct = ct.clavecct
        JOIN nomina_motor_cat_puesto cpp
          ON pl.puesto_id = cpp.id
        LEFT JOIN nomina_motor_cat_modelo m
          ON cpp.modelo_id = m.id
        JOIN nomina_motor_clave_federal_cat fc
          ON cpp.clave_federal_id = fc.id
        JOIN nomina_motor_puestos_cat pc
          ON cpp.puesto_id = pc.id
        JOIN nomina_motor_categorias_cat cc
          ON cpp.categoria_id = cc.id
        WHERE
              (:idRegistroEmpleado     IS NULL OR e.id_numero_empleado    = :idRegistroEmpleado)
          AND (:numeroEmpleado     IS NULL OR e.numero_empleado    = :numeroEmpleado)
          AND (:rfc              IS NULL OR p.rfc                  LIKE CONCAT('%',:rfc,'%'))
          AND (:nombre           IS NULL OR p.nombre               LIKE CONCAT('%',:nombre,'%'))
          AND (:primerApellido   IS NULL OR p.primer_apellido      LIKE CONCAT('%',:primerApellido,'%'))
          AND (:segundoApellido  IS NULL OR p.segundo_apellido     LIKE CONCAT('%',:segundoApellido,'%'))
          AND (:curp             IS NULL OR e.curp                 LIKE CONCAT('%',:curp,'%'))
          AND (:claveCct         IS NULL OR ct.clavecct            LIKE CONCAT('%',:claveCct,'%'))
          AND (:centroTrabajo    IS NULL OR ct.nombre              LIKE CONCAT('%',:centroTrabajo,'%'))
          AND (:plazaPresupuestal IS NULL OR pl.clave_presupuestal LIKE CONCAT('%',:plazaPresupuestal,'%'))
          AND (:claveFederal     IS NULL OR fc.cvefed              LIKE CONCAT('%',:claveFederal,'%'))
          AND (:puesto           IS NULL OR pc.puesto_name         LIKE CONCAT('%',:puesto,'%'))
          AND (:categoria        IS NULL OR cc.categoria_name      LIKE CONCAT('%',:categoria,'%'))
          AND (:modeloId         IS NULL OR cpp.modelo_id          = :modeloId)
          AND (:modeloNombre     IS NULL OR m.nombre               LIKE CONCAT('%',:modeloNombre,'%'))
          AND (:codigoPago       IS NULL OR pl.codigo_pago         LIKE CONCAT('%',:codigoPago,'%'))
          AND (:unidad           IS NULL OR pl.unidad              LIKE CONCAT('%',:unidad,'%'))
          AND (:subUnidad        IS NULL OR pl.sub_unidad          LIKE CONCAT('%',:subUnidad,'%'))
          AND (:horas            IS NULL OR pl.horas               = :horas)
        """,
            nativeQuery = true
    )
    List<Object[]> findEmpleadosConFiltrosNative(
            @Param("idRegistroEmpleado")    Integer idRegistroEmpleado,
            @Param("numeroEmpleado")    String  numeroEmpleado,
            @Param("rfc")               String rfc,
            @Param("nombre")            String nombre,
            @Param("primerApellido")    String primerApellido,
            @Param("segundoApellido")   String segundoApellido,
            @Param("curp")              String curp,
            @Param("claveCct")          String claveCct,
            @Param("centroTrabajo")     String centroTrabajo,
            @Param("plazaPresupuestal") String plazaPresupuestal,
            @Param("claveFederal")      String claveFederal,
            @Param("puesto")            String puesto,
            @Param("categoria")         String categoria,
            @Param("modeloId")          Integer modeloId,
            @Param("modeloNombre")      String modeloNombre,
            @Param("codigoPago")        String codigoPago,
            @Param("unidad")            String unidad,
            @Param("subUnidad")         String subUnidad,
            @Param("horas")             Integer horas
    );
}

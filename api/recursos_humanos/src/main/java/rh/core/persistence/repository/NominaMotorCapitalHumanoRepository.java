package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaDTO;
import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaProyection;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.DatosPlazaCompletaProyection;
import rh.core.persistence.model.NominaMotorCapitalHumanoEntity;

public interface NominaMotorCapitalHumanoRepository extends JpaRepository<NominaMotorCapitalHumanoEntity, Integer> {

    Optional<NominaMotorCapitalHumanoEntity> findByClavePresupuestal(String clavePresupuestal);



    /**
     * 4) Buscar por clave federal (cf.cvefed)
     */
    @Query(value = """
        SELECT
            p.id         AS plaza_id,
            p.clave_presupuestal  AS clavePresupuestal,
            cf.cvefed    AS cvefed,
            p.cod  AS cod,
            p.cons AS cons,
            p.horas AS horas,
            p.unidad     AS unidad,
            p.sub_unidad AS subUnidad,
            p.motivo AS motivo,
            p.nivel_sueldo  AS nivel_sueldo,
            p.numero AS numero, 
            p.cve_fed_id AS cve_fed_id ,
            es.descripcion AS estatus
        FROM nomina_motor_capital_humano_plazas p
        INNER JOIN nomina_motor_clave_federal_cat cf ON p.cve_fed_id = cf.id
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id 
        WHERE cf.cvefed = :claveFed
        """,
            countQuery = """
        SELECT count(*)
        FROM nomina_motor_capital_humano_plazas p
        INNER JOIN nomina_motor_clave_federal_cat cf ON p.cve_fed_id = cf.id
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id 
        WHERE cf.cvefed = :claveFed
        """,
            nativeQuery = true)
    Page<DatosCapitalHumanoPlazaProyection> findByClaveFederal(
            @Param("claveFed") String claveFed,
            Pageable pageable
    );

    @Query(value = """
        SELECT
            p.id         AS plaza_id,
            p.clave_presupuestal  AS clavePresupuestal,
            cf.cvefed    AS cvefed,
            p.cod  AS cod,
            p.cons AS cons,
            p.horas AS horas,
            p.unidad     AS unidad,
            p.sub_unidad AS subUnidad,
            p.motivo AS motivo,
            p.nivel_sueldo  AS nivel_sueldo,
            p.numero AS numero, 
            p.cve_fed_id AS cve_fed_id ,
            es.descripcion AS estatus
        FROM nomina_motor_capital_humano_plazas p
        INNER JOIN nomina_motor_clave_federal_cat cf ON p.cve_fed_id = cf.id
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id 
        WHERE p.estatus_id  = :estatusPlazaId
        """,
            countQuery = """
        SELECT count(*)
        FROM nomina_motor_capital_humano_plazas p
        INNER JOIN nomina_motor_clave_federal_cat cf ON p.cve_fed_id = cf.id
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id 
        WHERE p.estatus_id  = :estatusPlazaId
        """,
            nativeQuery = true)
    Page<DatosCapitalHumanoPlazaProyection> getListaPlazasFiltro( Pageable pageable,  @Param("estatusPlazaId") Integer estatusPlazaId );

    
    /**
     * Buscar por RFC
     */
    @Query(value = """
        SELECT
            p.id         AS plaza_id,
            p.clave_presupuestal  AS clavePresupuestal,
            cf.cvefed    AS cvefed,
            p.cod  AS cod,
            p.cons AS cons,
            p.horas AS horas,
            p.unidad     AS unidad,
            p.sub_unidad AS subUnidad,
            p.motivo AS motivo,
            p.nivel_sueldo  AS nivel_sueldo,
            p.numero AS numero, 
            p.cve_fed_id AS cve_fed_id ,
            es.descripcion AS estatus
        FROM nomina_motor_capital_humano_plazas p
        INNER JOIN nomina_motor_clave_federal_cat cf ON p.cve_fed_id = cf.id
        INNER JOIN nomina_motor_empleado_capital_humano_plazas emmp ON p.id = emmp.capital_humano_id 
        INNER JOIN empleado e ON e.id_numero_empleado = emmp.empleado_id
        INNER JOIN persona pr ON e.id_persona = pr.id_persona 
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id 
        WHERE pr.rfc = :rfc
        """,
            countQuery = """
        SELECT count(*)
        FROM nomina_motor_capital_humano_plazas p
        INNER JOIN nomina_motor_clave_federal_cat cf ON p.cve_fed_id = cf.id
        INNER JOIN nomina_motor_empleado_capital_humano_plazas emmp ON p.id = emmp.capital_humano_id 
        INNER JOIN empleado e ON e.id_numero_empleado = emmp.empleado_id
        INNER JOIN persona pr ON e.id_persona = pr.id_persona
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id  
        WHERE pr.rfc = :rfc
        """,
            nativeQuery = true)
    Page<DatosCapitalHumanoPlazaProyection> findByRfc(
            @Param("rfc") String rfc,
            Pageable pageable
    );

    
    @Query("""
            SELECT new rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaDTO(
                p.id,
                p.clavePresupuestal,
                cf.cvefed,
                p.cod,
                p.cons,
                p.horas,
                p.motivo,
                p.unidad,
                p.subUnidad,
                p.nivelSueldo,
                p.numero,
                p.cvefed.id,
                es.descripcion
                )
            FROM\s
                NominaMotorCapitalHumanoEntity p
            INNER JOIN MotorNominaClaveFederalCatEntity cf ON p.cvefed.id = cf.id
            INNER JOIN EstatusPlazaEntity es ON p.estatusId = es.id 
            """)
    Page<DatosCapitalHumanoPlazaDTO> getListaPlazas( Pageable pageable );
    

    @Query(value = """
       SELECT
            p.id         AS plaza_id,
            p.clave_presupuestal  AS clavePresupuestal,
            cf.cvefed    AS cvefed,
            p.cod  AS cod,
            p.cons AS cons,
            p.horas AS horas,
            p.unidad     AS unidad,
            p.sub_unidad AS subUnidad,
            p.motivo AS motivo,
            p.nivel_sueldo  AS nivel_sueldo,
            p.numero AS numero, 
            p.cve_fed_id AS cve_fed_id ,
            es.descripcion AS estatus
        FROM nomina_motor_capital_humano_plazas p
        INNER JOIN nomina_motor_clave_federal_cat cf ON p.cve_fed_id = cf.id
        INNER JOIN nomina_motor_empleado_capital_humano_plazas empcph ON p.id = empcph.capital_humano_id 
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id 
        WHERE
            p.id  = :idPlaza AND empcph.fecha_fin IS NULL
       """, nativeQuery = true)
    Optional<DatosCapitalHumanoPlazaProyection> datosCapitalHumanoPlazaById(@Param("idPlaza") Long idPlaza);


    @Query(value = """
       SELECT
            p.id         AS plaza_id,
            p.clave_presupuestal  AS clavePresupuestal,
            cf.cvefed    AS cvefed,
            p.cod  AS cod,
            p.cons AS cons,
            p.horas AS horas,
            p.unidad     AS unidad,
            p.sub_unidad AS subUnidad,
            p.motivo AS motivo,
            p.nivel_sueldo  AS nivel_sueldo,
            p.numero AS numero, 
            p.cve_fed_id AS cve_fed_id ,
            es.descripcion AS estatus
        FROM nomina_motor_capital_humano_plazas p
        INNER JOIN nomina_motor_clave_federal_cat cf ON p.cve_fed_id = cf.id
        INNER JOIN nomina_motor_empleado_capital_humano_plazas empcph ON p.id = empcph.capital_humano_id 
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id 
        WHERE
            empcph.empleado_id  = :idEmpleado AND empcph.fecha_fin IS NULL
       """, nativeQuery = true)
    List<DatosCapitalHumanoPlazaProyection> datosCapitalHumanoPlazaByEmpleadoId(@Param("idEmpleado") Integer idEmpleado);

    @Query(value = """
       SELECT
            p.id         AS plaza_id,
            p.clave_presupuestal  AS clavePresupuestal,
            cf.cvefed    AS cvefed,
            p.cod  AS cod,
            p.cons AS cons,
            p.horas AS horas,
            p.unidad     AS unidad,
            p.sub_unidad AS subUnidad,
            p.motivo AS motivo,
            p.nivel_sueldo  AS nivel_sueldo,
            p.numero AS numero, 
            p.cve_fed_id AS cve_fed_id ,
            es.descripcion AS estatus
        FROM nomina_motor_capital_humano_plazas p
        INNER JOIN nomina_motor_clave_federal_cat cf ON p.cve_fed_id = cf.id
        INNER JOIN nomina_motor_empleado_capital_humano_plazas empcph ON p.id = empcph.capital_humano_id 
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id 
        WHERE
            empcph.empleado_id  = :idEmpleado AND empcph.fecha_fin IS NOT NULL
       """, nativeQuery = true)
    List<DatosCapitalHumanoPlazaProyection> datosCapitalHumanoPlazaHistoricoByEmpleadoId(@Param("idEmpleado") Integer idEmpleado);


    Optional<NominaMotorCapitalHumanoEntity> findById(Long id);
}

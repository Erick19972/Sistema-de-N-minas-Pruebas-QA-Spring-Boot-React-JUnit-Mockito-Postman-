package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.api.sistema.configuracion.nomina_motor_calculo.model.PlazaEmpleadoPuestoConceptoProjection;
import rh.api.sistema.configuracion.nomina_motor_utilerias.DTOPlazasLista;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.DatosPlazaCompletaDTO;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.DatosPlazaCompletaProyection;
import rh.api.sistema.configuracion.plazas.interfaces.PlazaEmpleadoProjection;
import rh.api.sistema.configuracion.plazas.interfaces.PlazaProjection;
import rh.core.persistence.model.NominaMotorCatPuestoEntity;
import rh.core.persistence.model.NominaMotorPlazaEntity;
 

@Repository
public interface NominaMotorPlazaRepository extends JpaRepository<NominaMotorPlazaEntity, Long> {

    //Optional<NominaMotorPlazaEntity> findByClaveCct(String clave);

    //List<NominaMotorPlazaEntity> findAllByP(String clave);

    Optional<NominaMotorPlazaEntity> findByPlazaConcat(String clave);

    List<NominaMotorPlazaEntity> findByPuesto(NominaMotorCatPuestoEntity puesto);

    @Query("SELECT p FROM NominaMotorPlazaEntity p ORDER BY p.id ASC")
    Page<DTOPlazasLista> findAllBy(Pageable pageable);

   /*@Query("""
            SELECT new rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.DatosPlazaCompletaDTO(
                p.id,
                p.claveCct,
                cf.cvefed,
                pn.name,
                c.name,
                p.plazaConcat,
                p.codigoPago,
                p.unidad,
                p.subUnidad,
                es.descripcion
                )
            FROM\s
                NominaMotorPlazaEntity p
            INNER JOIN NominaMotorCatPuestoEntity pc ON p.puestoId = pc.id
            INNER JOIN MotorNominaPuestoCatEntity pn ON pc.puestoId = pn.id
            INNER JOIN MotorNominaClaveFederalCatEntity cf ON pc.claveFederalId = cf.id
            INNER JOIN MotorNominaCategoriaCatEntity c ON pc.categoriaId = c.id
            INNER JOIN EstatusPlazaEntity es ON p.estatusId = es.id
            WHERE
                 p.estatusId = :estatusPlazaId 
            """)
    Page<DatosPlazaCompletaDTO> getListaPlazasFiltro( Pageable pageable,  @Param("estatusPlazaId") Integer estatusPlazaId ); */


        @Query(value = "SELECT "+
                "p.id AS plaza_id, "+
		        "p.clave_cct AS claveCct, "+
                "cf.cvefed AS cvefed, "+
                "pn.puesto_name AS puestoName, "+
                "c.categoria_name AS categoriaName, "+
                "p.plaza AS plaza, "+
                "p.codigo_pago AS codigoPago, "+
                "p.unidad AS unidad, "+
                "p.sub_unidad AS subUnidad, "+
                "es.descripcion AS estatus, "+
                "ct.id AS cct_id,"+
                "p.tipo_plaza_id AS tipo_plaza_id, "+
                "tplz.nombre AS nombreTipoPlaza "+
        "FROM "+
         "   nomina_motor_plazas p "+
        "INNER JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id "+
        "    INNER JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id "+
        "    INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id "+
        "    INNER JOIN nomina_motor_categorias_cat c ON pc.categoria_id = c.id "+
        "    INNER JOIN estatus_plazas es ON p.estatus_id = es.id "+
        "    INNER JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct "+
        "    INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id "+
        "WHERE "+
        "    tplz.nombre  = :tipoPlaza ",
     countQuery = "SELECT count(*) FROM nomina_motor_plazas p "+
        "INNER JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id "+
        "    INNER JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id "+
        "    INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id "+
        "    INNER JOIN nomina_motor_categorias_cat c ON pc.categoria_id = c.id "+
        "    INNER JOIN estatus_plazas es ON p.estatus_id = es.id "+
        "    INNER JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct "+
        "    INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id "+
        "WHERE "+
        "    tplz.nombre  = :tipoPlaza "
       , nativeQuery = true)
    Page<DatosPlazaCompletaProyection> getListaPorTipoPlaza( Pageable pageable,  @Param("tipoPlaza") String tipoPlaza );

    @Query(value = "SELECT "+
                "p.id AS plaza_id, "+
		        "p.clave_cct AS claveCct, "+
                "cf.cvefed AS cvefed, "+
                "pn.puesto_name AS puestoName, "+
                "c.categoria_name AS categoriaName, "+
                "p.plaza AS plaza, "+
                "p.codigo_pago AS codigoPago, "+
                "p.unidad AS unidad, "+
                "p.sub_unidad AS subUnidad, "+
                "es.descripcion AS estatus, "+
                "ct.id AS cct_id,"+
                "p.tipo_plaza_id AS tipo_plaza_id, "+
                "tplz.nombre AS nombreTipoPlaza "+
        "FROM "+
         "   nomina_motor_plazas p "+
        "INNER JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id "+
        "    INNER JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id "+
        "    INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id "+
        "    INNER JOIN nomina_motor_categorias_cat c ON pc.categoria_id = c.id "+
        "    INNER JOIN estatus_plazas es ON p.estatus_id = es.id "+
        "    INNER JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct "+
        "    INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id "+
        "WHERE "+
        "    p.estatus_id  = :estatusPlazaId ",
     countQuery = "SELECT count(*) FROM nomina_motor_plazas p "+
        "INNER JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id "+
        "    INNER JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id "+
        "    INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id "+
        "    INNER JOIN nomina_motor_categorias_cat c ON pc.categoria_id = c.id "+
        "    INNER JOIN estatus_plazas es ON p.estatus_id = es.id "+
        "    INNER JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct "+
        "    INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id "+
        "WHERE "+
        "    p.estatus_id  = :estatusPlazaId "
       , nativeQuery = true)
    Page<DatosPlazaCompletaProyection> getListaPlazasFiltro( Pageable pageable,  @Param("estatusPlazaId") Integer estatusPlazaId );

    @Query("""
            SELECT new rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.DatosPlazaCompletaDTO(
                p.id,
                ct.claveCct,
                cf.cvefed,
                pn.name,
                c.name,
                p.plazaConcat,
                p.codigoPago,
                p.unidad,
                p.subUnidad,
                ct.id,
                p.puesto.id,
                p.horas,
                p.tipoPlaza.id,
                tplaz.nombre
                )
            FROM\s
                NominaMotorPlazaEntity p
            INNER JOIN NominaMotorCatPuestoEntity pc ON p.puesto.id = pc.id
            INNER JOIN MotorNominaPuestoCatEntity pn ON pc.puestoId = pn.id
            INNER JOIN MotorNominaClaveFederalCatEntity cf ON pc.claveFederalId = cf.id
            INNER JOIN MotorNominaCategoriaCatEntity c ON pc.categoriaId = c.id
            INNER JOIN MotorNominaCentroTrabajoEntity ct ON p.centroTrabajo.claveCct = ct.claveCct
            INNER JOIN NominaMotorTipoPlaza tplaz ON p.tipoPlaza.id = tplaz.id
            """)
    Page<DatosPlazaCompletaDTO> getListaPlazas( Pageable pageable );
    //     

     @Query(value = "SELECT e.id, e.puesto_id AS puestoId, " +
                    " e.clave_cct AS claveCct, e.clave_presupuestal AS clavePresupuestal, e.con_plaza AS conPlaza, e.horas, " +
                    " e.categoria_puesto AS categoriaPuesto, e.codigo_pago AS codigoPago, e.unidad,"+
                    " e.sub_unidad AS subUnidad, e.plaza plazaConcat,  e.estatus_id, emmp.fecha_inicio AS desde ,emmp.fecha_fin AS hasta," +
                    " cct.serreg as region  "+
                    " FROM nomina_motor_plazas e "+
            " INNER JOIN nomina_motor_empleado_plazas emmp ON e.id = emmp.plaza_id "+
            " INNER JOIN nomina_motor_centros_de_trabajo cct ON e.clave_cct = cct.clavecct "+
            " WHERE  " +
            " emmp.empleado_id = :empleadoId and emmp.fecha_fin IS NULL", nativeQuery = true) 
            List<PlazaEmpleadoProjection> getPlazasByEmpleadoId(@Param("empleadoId") Integer empleadoId);


    @Query(value = "SELECT e.id, e.puesto_id AS puestoId, " +
                    " e.clave_cct AS claveCct, e.clave_presupuestal AS clavePresupuestal, e.con_plaza AS conPlaza, e.horas, " +
                    " e.categoria_puesto AS categoriaPuesto, e.codigo_pago AS codigoPago, e.unidad,"+
                    " e.sub_unidad AS subUnidad, e.plaza plazaConcat,  e.estatus_id, emmp.fecha_inicio AS desde ,emmp.fecha_fin AS hasta, "+
                    " cct.serreg as region  " +
                    " FROM nomina_motor_plazas e "+
            " INNER JOIN nomina_motor_empleado_plazas emmp ON e.id = emmp.plaza_id "+
            " INNER JOIN nomina_motor_centros_de_trabajo cct ON e.clave_cct = cct.clavecct "+
            " WHERE  " +
            " emmp.empleado_id = :empleadoId and emmp.fecha_fin IS NOT NULL", nativeQuery = true) 
            List<PlazaEmpleadoProjection> getPlazasHistoricoByEmpleadoId(@Param("empleadoId") Integer empleadoId);

    
    @Query(value = """
       SELECT
		        p.clave_cct AS claveCct,
                cf.cvefed AS claveFederal,
                pn.puesto_name AS puesto,
                c.categoria_name AS categoria,
                p.plaza AS plaza,
                p.horas AS hrs,
                p.codigo_pago AS codigoPago,
                p.unidad,
                p.sub_unidad AS subUnidad,
                p.clave_presupuestal AS plazaPresupuestal,
                ct.nombre AS nombreCct
        FROM
            public.nomina_motor_plazas p
        INNER JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id
            INNER JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id
            INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id
            INNER JOIN nomina_motor_categorias_cat c ON pc.categoria_id = c.id
            LEFT JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct
            INNER JOIN nomina_motor_empleado_plazas emmp ON p.id = emmp.plaza_id 
        WHERE
            p.id  = :idPlaza AND emmp.fecha_fin IS NULL
       """, nativeQuery = true)
    List<PlazaProjection> listarDatosPlazaById(@Param("idPlaza") Long idPlaza);

    @Query(value = """
       SELECT
		        p.clave_cct AS claveCct,
                cf.cvefed AS claveFederal,
                pn.puesto_name AS puesto,
                c.categoria_name AS categoria,
                p.plaza AS plaza,
                p.horas AS hrs,
                p.codigo_pago AS codigoPago,
                p.unidad,
                p.sub_unidad AS subUnidad,
                p.clave_presupuestal AS plazaPresupuestal,
                ct.nombre AS nombreCct
        FROM
            public.nomina_motor_plazas p
        INNER JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id
            INNER JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id
            INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id
            INNER JOIN nomina_motor_categorias_cat c ON pc.categoria_id = c.id
            LEFT JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct
            INNER JOIN nomina_motor_empleado_plazas emmp ON p.id = emmp.plaza_id 
        WHERE
            p.id  = :idPlaza AND emmp.fecha_fin IS NULL
       """, nativeQuery = true)
    Optional<PlazaProjection> datosPlazaById(@Param("idPlaza") Long idPlaza);
    
 // 
  

    @Query(value = 
       "SELECT " +
		   " plz.id, " +
           " plz.plaza," +
           " plz.puesto_id," +
           " plz.clave_cct," +
           " plz.clave_presupuestal," +
           " plz.con_plaza," +
           " plz.horas," +
           " plz.categoria_puesto," +
           " plz.codigo_pago," +
           " plz.unidad," +
           " plz.sub_unidad," +
           " plz.dividir_plaza, "+
           " plz.estatus_id" +
        " FROM " +
            " nomina_motor_plazas plz " +
        " WHERE " +
            "  puesto_id = :puesto_id" 

       , nativeQuery = true)
    List<NominaMotorPlazaEntity> listarPlazasByPuesto(
        @Param("puesto_id") Long puesto_id
        );


    @Query(value = """
        SELECT
            p.id AS plaza_id,
            p.clave_cct AS claveCct,
            cf.cvefed AS cvefed,
            pn.puesto_name AS puestoName,
            c.categoria_name AS categoriaName,
            p.plaza AS plaza,
            p.codigo_pago AS codigoPago,
            p.unidad AS unidad,
            p.sub_unidad AS subUnidad,
            es.descripcion AS estatus,
            ct.id        AS cct_id,
            p.tipo_plaza_id AS tipo_plaza_id, 
            tplz.nombre AS nombreTipoPlaza 
        FROM nomina_motor_plazas p
        INNER JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id
        INNER JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id
        INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id
        INNER JOIN nomina_motor_categorias_cat c ON pc.categoria_id = c.id
        INNER JOIN estatus_plazas es ON p.estatus_id = es.id
        INNER JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct
        INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id 
        WHERE ct.clavecct = :claveCct
        """,
            countQuery = """
        SELECT count(*)
        FROM nomina_motor_plazas p
        INNER JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct
        INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id 
        WHERE ct.clavecct = :claveCct
        """,
            nativeQuery = true)
    Page<DatosPlazaCompletaProyection> findByCentroTrabajoClaveCct(
            @Param("claveCct") String claveCct,
            Pageable pageable
    );


    /**
     * 3) Buscar por nombre de puesto (pn.puesto_name)
     */
    @Query(value = """
        SELECT
            p.id         AS plaza_id,
            p.clave_cct  AS claveCct,
            cf.cvefed    AS cvefed,
            pn.puesto_name  AS puestoName,
            c.categoria_name AS categoriaName,
            p.plaza      AS plaza,
            p.codigo_pago AS codigoPago,
            p.unidad     AS unidad,
            p.sub_unidad AS subUnidad,
            es.descripcion AS estatus,
            ct.id        AS cct_id,
            p.tipo_plaza_id AS tipo_plaza_id, 
            tplz.nombre AS nombreTipoPlaza 
        FROM nomina_motor_plazas p
        INNER JOIN nomina_motor_cat_puesto    pc ON p.puesto_id = pc.id
        INNER JOIN nomina_motor_puestos_cat   pn ON pc.puesto_id = pn.id
        INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id
        INNER JOIN nomina_motor_categorias_cat   c  ON pc.categoria_id = c.id
        INNER JOIN estatus_plazas            es ON p.estatus_id = es.id
        INNER JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct
        INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id 
        WHERE pn.puesto_name = :puestoName
        """,
            countQuery = """
        SELECT count(*)
        FROM nomina_motor_plazas p
        INNER JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id
        INNER JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id
        INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id 
        WHERE pn.puesto_name = :puestoName
        """,
            nativeQuery = true)
    Page<DatosPlazaCompletaProyection> findByPuesto(
            @Param("puestoName") String puestoName,
            Pageable pageable
    );

    /**
     * 4) Buscar por clave federal (cf.cvefed)
     */
    @Query(value = """
        SELECT
            p.id         AS plaza_id,
            p.clave_cct  AS claveCct,
            cf.cvefed    AS cvefed,
            pn.puesto_name  AS puestoName,
            c.categoria_name AS categoriaName,
            p.plaza      AS plaza,
            p.codigo_pago AS codigoPago,
            p.unidad     AS unidad,
            p.sub_unidad AS subUnidad,
            es.descripcion AS estatus,
            ct.id        AS cct_id,
            p.tipo_plaza_id AS tipo_plaza_id, 
            tplz.nombre AS nombreTipoPlaza 
        FROM nomina_motor_plazas p
        INNER JOIN nomina_motor_cat_puesto    pc ON p.puesto_id = pc.id
        INNER JOIN nomina_motor_puestos_cat   pn ON pc.puesto_id = pn.id
        INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id
        INNER JOIN nomina_motor_categorias_cat   c  ON pc.categoria_id = c.id
        INNER JOIN estatus_plazas            es ON p.estatus_id = es.id
        INNER JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct
        INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id 
        WHERE cf.cvefed = :claveFed
        """,
            countQuery = """
        SELECT count(*)
        FROM nomina_motor_plazas p
        INNER JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id
        INNER JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id
        INNER JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id 
        WHERE cf.cvefed = :claveFed
        """,
            nativeQuery = true)
    Page<DatosPlazaCompletaProyection> findByClaveFederal(
            @Param("claveFed") String claveFed,
            Pageable pageable
    );

    //Busqueda multiflitro
 @Query(
        value = """
            SELECT
                p.id AS plaza_id,
                ct.clavecct AS claveCct,
                cf.cvefed AS cvefed,
                pc.id AS puesto_id,
                pn.puesto_name AS puestoName,
                c.categoria_name AS categoriaName,
                p.plaza AS plaza,
                p.codigo_pago AS codigoPago,
                p.unidad AS unidad,
                p.sub_unidad AS subUnidad,
                es.descripcion AS estatus,
                ct.id AS cct_id,
                p.horas AS hora,
                tplz.id AS tipo_plaza_id,
                tplz.nombre AS nombreTipoPlaza
            FROM
                nomina_motor_plazas p
                LEFT JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id
                LEFT JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct
                LEFT JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id
                LEFT JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id
                LEFT JOIN nomina_motor_categorias_cat c ON pc.categoria_id = c.id
                LEFT JOIN estatus_plazas es ON p.estatus_id = es.id
                LEFT JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id
            WHERE
                (CAST(:estatusId AS INTEGER) IS NULL OR p.estatus_id = :estatusId) AND
                (:claveCct IS NULL OR ct.clavecct ILIKE CONCAT('%', :claveCct, '%')) AND
                (:puestoName IS NULL OR pn.puesto_name ILIKE CONCAT('%', :puestoName, '%')) AND
                (:claveFed IS NULL OR cf.cvefed ILIKE CONCAT('%', :claveFed, '%')) AND
                (:tipoPlaza IS NULL OR tplz.nombre ILIKE CONCAT('%', :tipoPlaza, '%'))
        """,
        countQuery = """
            SELECT count(*)
            FROM
                nomina_motor_plazas p
                LEFT JOIN nomina_motor_cat_puesto pc ON p.puesto_id = pc.id
                LEFT JOIN nomina_motor_centros_de_trabajo ct ON p.clave_cct = ct.clavecct
                LEFT JOIN nomina_motor_puestos_cat pn ON pc.puesto_id = pn.id
                LEFT JOIN nomina_motor_clave_federal_cat cf ON pc.clave_federal_id = cf.id
                LEFT JOIN nomina_motor_categorias_cat c ON pc.categoria_id = c.id
                LEFT JOIN estatus_plazas es ON p.estatus_id = es.id
                LEFT JOIN nomina_motor_tipo_plazas tplz ON p.tipo_plaza_id = tplz.id
            WHERE
                (CAST(:estatusId AS INTEGER) IS NULL OR p.estatus_id = :estatusId) AND
                (:claveCct IS NULL OR ct.clavecct ILIKE CONCAT('%', :claveCct, '%')) AND
                (:puestoName IS NULL OR pn.puesto_name ILIKE CONCAT('%', :puestoName, '%')) AND
                (:claveFed IS NULL OR cf.cvefed ILIKE CONCAT('%', :claveFed, '%')) AND
                (:tipoPlaza IS NULL OR tplz.nombre ILIKE CONCAT('%', :tipoPlaza, '%'))
        """,
        nativeQuery = true
    )
    Page<DatosPlazaCompletaProyection> findPlazasByMultiFilter(
            @Param("estatusId") Integer estatusId,
            @Param("claveCct") String claveCct,
            @Param("puestoName") String puestoName,
            @Param("claveFed") String claveFed,
            @Param("tipoPlaza") String tipoPlaza,
            Pageable pageable);


    @Query("SELECT e FROM NominaMotorPlazaEntity e ")
    Page<NominaMotorPlazaEntity> findByPage(Pageable pageable);
}

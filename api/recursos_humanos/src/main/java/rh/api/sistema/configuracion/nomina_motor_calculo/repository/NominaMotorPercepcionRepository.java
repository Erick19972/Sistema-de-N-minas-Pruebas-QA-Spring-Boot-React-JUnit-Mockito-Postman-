package rh.api.sistema.configuracion.nomina_motor_calculo.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorPercepcionEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaConceptoReglaProjection;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.NominaEmpleadoInfoProjection;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.PercepcionesTabularesProjection;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.PlazaEmpleadoPuestoConceptoProjection;
/**
 * Repositorio para manejar la persistencia de la entidad {@link NominaMotorPercepcionEntity}.
 * <p>
 * Extiende {@link JpaRepository} para proporcionar operaciones CRUD y de paginación
 * de manera predeterminada.
 * </p>
 */
@Repository
public interface NominaMotorPercepcionRepository extends JpaRepository<NominaMotorPercepcionEntity, Long> {

    @Query(value =
    "select " +
    "    nmp.id as id, " +
    "    nmeo.id as idMovimiento, " +
    "    nmeo.percepcion_id as idConcepto, " +
    "    nmeo.empleado_id as idEmpleado, " +
    "    nmeo.tipo_calculo as tipoCalculo, " +
    "    COALESCE(nmeo.monto, 0) as monto, " +
    "    nmp.codigo_estatal as codigoEstatal, " +
    "    nmp.codigo_federal as codigoFederal, " +
    "    nmp.descripcion as descripcion, " +
    "    COALESCE(nmp.orden_ejecucion, 0)  as ordenEjecucion, " +
    "    nmp.tipo as tipo, " +
    "    COALESCE(nmcrp.tipo_regla, nmcr.tipo_regla) as tipoRegla, " +
    "    COALESCE(nmcrp.contenido_regla, nmcr.contenido_regla) as contenidoRegla, " +
    "    COALESCE(nmp.isr_exento, false) AS isrExento, " +
    "    COALESCE(nmp.isr_parcial, false) AS isrParcialmenteExento, " +
    "    COALESCE(nmp.es_piramidal, false) AS piramidal, " +
    "    COALESCE(nmp.isstezac, false) AS isstezac, " +
    "    COALESCE(nmp.isr_personalizado, false) AS isrPersonalizado, " +
    "    nmcrp_isr.tipo_regla as tipoReglaIsrPersonalizado, " +
    "    nmcrp_isr.contenido_regla as contenidoReglaIsrPersonalizado, " +
    "    COALESCE(nmp.visiblerecibo, true) AS visibleRecibo, " +
    "    COALESCE(nmp.tipo_concepto, 'P') AS tipoConcepto, " +
    " NULLIF(nmeo.desde, 0) as desde, " +
    " NULLIF(nmeo.hasta, 0) as hasta,  " +
    "  COALESCE(  " +
    "  CASE  " +
    "  WHEN nmp.valor_parcial_isr ~ '^-?\\d+(\\.\\d+)?$'   " +
    "  THEN CAST(nmp.valor_parcial_isr AS numeric)  " +
    "  ELSE 0  " +
    "  END,   " +
    "  0  " +
    "  ) AS valorReferenciaEconomicaExenta,  " +
    "    nmp.valor_referencia_economica as tipoReferenciaEconomicaExenta " +
    "from nomina_motor_empleado_por_oficio nmeo " +
    "join nomina_motor_percepciones nmp on nmeo.percepcion_id = nmp.id " +
    "left join nomina_motor_concepto_regla nmcr on nmp.id_regla = nmcr.id " +
    "left join nomina_motor_pension_alimenticia nmpa on nmeo.id=nmpa.id_concepto_empleado_oficio "+
    "left join nomina_motor_concepto_regla nmcrp on nmpa.id_regla = nmcrp.id "+
    "left join nomina_motor_concepto_regla nmcrp_isr on nmp.id_regla_isr_personalizado = nmcrp_isr.id "+
    "where nmeo.empleado_id = :idEmpleado " +
    " AND :quincena >= NULLIF(nmeo.desde, 0) " +
    " AND ( " +
    " NULLIF(nmeo.hasta, 0) = 999999 " +
    " OR :quincena <= NULLIF(nmeo.hasta, 0) " +
    " ) "
    ,
    nativeQuery = true)
    List<NominaEmpleadoInfoProjection> findInfoByEmpleadoId(@Param("idEmpleado") Long idEmpleado, @Param("quincena") Integer quincena);

    @Query(value =
        "SELECT " +
            " p.id AS id," +
            " tbp.puesto_id AS puesto," +
            " tbp.cve_fed_id AS claveFederal," +
            " tbp.categoria_id AS categoria," +
            " tbp.ammount AS monto," +
            " p.codigo_estatal AS codigoEstatal," +
            " p.codigo_federal AS codigoFederal," +
            " p.descripcion," +
            " p.formula_description AS formulaDescripcion," +
            " COALESCE(p.isr_exento,false) AS isrExento," +
            " COALESCE(p.isr_parcial,false) AS isrParcialmenteExento," +
            " COALESCE(p.es_piramidal,false) as piramidal," +
            " COALESCE(p.isstezac, false) AS isstezac," +
            " COALESCE(p.isr_personalizado, false) AS isrPersonalizado, " +
            " COALESCE(p.visiblerecibo, true) AS visibleRecibo," +
            " p.tipo, " +
            " COALESCE(p.tipo_concepto, 'P') AS tipoConcepto, " +
            " COALESCE(p.orden_ejecucion, 0) AS ordenEjecucion, " +
            "  COALESCE(  " +
            "  CASE  " +
            "  WHEN p.valor_parcial_isr ~ '^-?\\d+(\\.\\d+)?$'   " +
            "  THEN CAST(p.valor_parcial_isr AS numeric)  " +
            "  ELSE 0  " +
            "  END,   " +
            "  0  " +
            "  ) AS valorReferenciaEconomicaExenta,  " +
            "    p.valor_referencia_economica as tipoReferenciaEconomicaExenta " +
         " FROM " +
             " public.nomina_motor_tabuladores tbp " +
         " JOIN " +
             " public.nomina_motor_percepciones p ON tbp.percepcion_id = p.id  " +
         " WHERE " +
         "      tbp.tabulador_nombre_id = :idTabulador  " +
         " AND "+
         "      tbp.tipo_tabulador_id = :tipoTabulador  " +
         " AND "+
             " tbp.percepcion_id is not null   " +
         " AND "+
             " tbp.categoria_id =  :idCategoria  " +
         " AND " +
              " tbp.cve_fed_id = :idClaveFed " +
         " AND " +
             " tbp.puesto_id = :idPuesto " +
         " AND " +
             " tbp.ammount > 0 "  // excluye montos cero
        , nativeQuery = true)
     List<PercepcionesTabularesProjection> listarPercepcionesPorFiltro(
         @Param("idCategoria") Long idCategoria,
         @Param("idClaveFed") Long idClaveFed,
         @Param("idPuesto") Long idPuesto,
         @Param("tipoTabulador") Integer tipoTabulador,
         @Param("idTabulador") Long idTabulador
         );

         @Query(value =
         "select " +
         "    nmp.id as id, " +
         "    nmp.codigo_estatal as codigoEstatal, " +
         "    nmp.codigo_federal as codigoFederal, " +
         "    nmp.descripcion as descripcion, " +
         "    COALESCE(nmp.orden_ejecucion, 0)  as ordenEjecucion, " +
         "    nmp.tipo as tipo, " +
         "    nmcr.tipo_regla as tipoRegla, " +
         "    nmcr.contenido_regla as contenidoRegla, " +
         "    COALESCE(nmp.isr_exento, false) AS isrExento, " +
         "    COALESCE(nmp.isr_parcial, false) AS isrParcialmenteExento," +
         "    COALESCE(nmp.es_piramidal, false) AS piramidal, " +
         "    COALESCE(nmp.isstezac, false) AS isstezac, " +
         "    COALESCE(nmp.isr_personalizado, false) AS isrPersonalizado, " +
         "    nmcrp_isr.tipo_regla as tipoReglaIsrPersonalizado, " +
         "    nmcrp_isr.contenido_regla as contenidoReglaIsrPersonalizado, " +
         "    COALESCE(nmp.visiblerecibo, true) AS visibleRecibo," +
         "    COALESCE(nmp.tipo_concepto, 'P') AS tipoConcepto, " +
         "  COALESCE(  " +
         "  CASE  " +
         "  WHEN nmp.valor_parcial_isr ~ '^-?\\d+(\\.\\d+)?$'   " +
         "  THEN CAST(nmp.valor_parcial_isr AS numeric)  " +
         "  ELSE 0  " +
         "  END,   " +
         "  0  " +
         "  ) AS valorReferenciaEconomicaExenta,  " +
         "    nmp.valor_referencia_economica as tipoReferenciaEconomicaExenta " +
         "from nomina_motor_percepciones nmp " +
         "left join nomina_motor_concepto_regla nmcr on nmp.id_regla = nmcr.id " +
         "left join nomina_motor_concepto_regla nmcrp_isr on nmp.id_regla_isr_personalizado = nmcrp_isr.id ",
         nativeQuery = true)
         List<NominaConceptoReglaProjection> findAllWithRegla();



    @Query(value = "SELECT "+
    " emp.numero_empleado as numeroEmpleado,"+
    " emmp.empleado_id as empleadoId," +
    " emmp.plaza_id as plazaId, " +
    " nmcp.id as catPuestoId,"+
    " nmcp.clave_federal_id as claveFederalId,"+
    " nmcp.categoria_id as categoriaId, "+
    " nmcp.modelo_id as modeloId, "+
    " nmcp.nivel as nivel, "+
    " nmcp.tipo_modelo as tipoModelo, "+
    " nmcp.tipo_nomina as tipoEmpleadoPlaza, "+
    " e.id, nmcp.puesto_id  AS puestoId, " +
    " e.clave_cct AS claveCct, e.clave_presupuestal AS clavePresupuestal, e.con_plaza AS conPlaza, e.horas, " +
    " e.categoria_puesto AS categoriaPuesto, e.codigo_pago AS codigoPago, e.unidad,"+
    " e.sub_unidad AS subUnidad, e.plaza plazaConcat,  e.estatus_id, emmp.fecha_inicio AS desde ,emmp.fecha_fin AS hasta, "+
    " p.rfc,p.nombre ,  "+
    " p.primer_apellido as primerApellido,p.segundo_apellido as segundoApellido,"+
    " emp.email, emp.telefono, "+
    " emp.nss, emp.curp, "+
    " pc.puesto_name as descPuesto,"+
    " cfc.cvefed as descClaveFederal ,"+
    " cc.categoria_name as descCategoria, "+
    " COALESCE(CAST(EXTRACT(YEAR FROM AGE(NOW(), fecha_alta)) AS INTEGER), 0) AS anioServicio, " +
    " COALESCE(regisste.porcentaje, :porcentajeDefaultIsssteZac)  AS porcentajeEmpleadoIssstezac, " +
    " emp.cuenta_clabe as cuentaClabe, " +
    " emp.banco, "  +
    " emp.codigo_postal as codigoPostal, " +
    " emp.tipo_empleado as tipoEmpleado, " +
    " ct.serreg as region, " +
    " ct.habilitado, " +
    " ct.zon_escolar as zonaEscolar, " +
    " ct.cct_zona as cctZona, " +
    " ct.cct_serreg as cctRegion, " +
    " cm.nombre as nombreModelo, " +
    " cm.sub_nombre as subNombreModelo " +
    " FROM nomina_motor_plazas e "+
    " INNER JOIN nomina_motor_empleado_plazas emmp ON e.id = emmp.plaza_id "+
    " INNER JOIN nomina_motor_cat_puesto nmcp ON e.puesto_id = nmcp.id "+
    " INNER JOIN empleado emp ON emmp.empleado_id = emp.id_numero_empleado "+
    " INNER JOIN persona p ON emp.id_persona = p.id_persona " +
    " INNER JOIN nomina_motor_puestos_cat pc ON nmcp.puesto_id = pc.id " +
    " INNER JOIN nomina_motor_clave_federal_cat cfc ON nmcp.clave_federal_id = cfc.id " +
    " INNER JOIN nomina_motor_categorias_cat cc ON nmcp.categoria_id = cc.id " +
    " LEFT JOIN regimen_issstezac regisste ON regisste.id_issstezac = emp.id_issstezac " +
    " LEFT JOIN nomina_motor_centros_de_trabajo ct ON e.clave_cct = ct.clavecct " +
    " LEFT JOIN  nomina_motor_cat_modelo  cm ON nmcp.modelo_id =  cm.id  " +
    " WHERE  " +
    " emmp.empleado_id = :empleadoId "+
    " and emmp.plaza_id = :plazaId " +
    " and periodo_inicio IS NOT NULL " +
    " AND periodo_inicio <> 0 " +
    " and :quincena BETWEEN periodo_inicio and COALESCE(periodo_fin, 999999) "
    , nativeQuery = true)
    List<PlazaEmpleadoPuestoConceptoProjection> getPlazaPuestoByEmpleadoIdAndPlazaId(@Param("empleadoId") Long empleadoId,
        @Param("plazaId") Long plazaId,
        @Param("porcentajeDefaultIsssteZac") BigDecimal porcentajeDefaultIsssteZac,
        @Param("quincena") Integer quincena
        );

}
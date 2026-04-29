package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rh.api.sistema.configuracion.nomina_concepto_percepciones.interfaces.PercepcionesTabuladorBaseConPlanProjection;
import rh.core.persistence.model.NominaConceptoPercepcionesEntity;

import java.util.List;

public interface NominaConceptoPercepcionesRepository extends JpaRepository<NominaConceptoPercepcionesEntity, Integer> {

    List<NominaConceptoPercepcionesEntity> findAllById(Long Id);

    @Query(value = 
       "SELECT " +
		   " tbp.puesto_id AS puesto," +
           " tbp.cve_fed_id AS claveFederal," +
           " tbp.categoria_id AS categoria," +
           " tbp.ammount AS monto," +
           " p.codigo_estatal AS codigoEstatal," +
           " p.codigo_federal AS codigoFederal," +
           " p.descripcion," +
           " p.formula_description AS formulaDescripcion," +
           " p.grava_isr AS gravaISR," +
           " p.periodicidad," +
           " p.tipo " +
        " FROM " +
            " public.nomina_motor_tabulador_base_con_plan tbp " +
        " JOIN " +
            " public.nomina_motor_percepciones p ON tbp.percepcion_id = p.id  " +
        " WHERE " +
            " tbp.percepcion_id is not null   " +
        " AND "+
            " (:cat_name IS NULL OR tbp.categoria_id = (select id from public.nomina_motor_categorias_cat where categoria_name = :cat_name)  ) " +
        " AND " +
             " (:cve_fed IS NULL OR tbp.cve_fed_id = (select id from public.nomina_motor_clave_federal_cat  where cvefed= :cve_fed) ) " +
        " AND " + 
            " (:puesto_name IS NULL OR tbp.puesto_id = (select id from public.nomina_motor_puestos_cat  where puesto_name = :puesto_name) ) "

       , nativeQuery = true)
    List<PercepcionesTabuladorBaseConPlanProjection> listarPercepcionesPorFiltro(
        @Param("cat_name") String cat_name,
        @Param("cve_fed") String cve_fed,
        @Param("puesto_name") String puesto_name
        );


    @Query(value = 
       "SELECT " +
		   " tbp.puesto_id AS puesto," +
           " tbp.cve_fed_id AS claveFederal," +
           " tbp.categoria_id AS categoria," +
           " tbp.ammount AS monto," +
           " p.codigo_estatal AS codigoEstatal," +
           " p.codigo_federal AS codigoFederal," +
           " p.descripcion," +
           " p.formula_description AS formulaDescripcion," +
           " p.grava_isr AS gravaISR," +
           " p.periodicidad," +
           " p.tipo " +
        " FROM " +
            " public.nomina_motor_tabulador_base_con_plan tbp " +
        " JOIN " +
            " public.nomina_motor_percepciones p ON tbp.percepcion_id = p.id  " +
        " WHERE " +
            " tbp.percepcion_id is not null   " +
        " AND "+
            "  tbp.categoria_id = :cat_id  " +
        " AND " +
             "   tbp.cve_fed_id = :cve_fed_id  " +
        " AND " + 
            " tbp.puesto_id = :puesto_id  "

       , nativeQuery = true)
    List<PercepcionesTabuladorBaseConPlanProjection> listarPercepcionesPorFiltro(
        @Param("cat_id") Integer cat_id,
        @Param("cve_fed_id") Integer cve_fed_id,
        @Param("puesto_id") Integer puesto_id
        );
        @Query(value =
        "SELECT " +
            " tbp.puesto_id AS puesto," +
            " tbp.cve_fed_id AS claveFederal," +
            " tbp.categoria_id AS categoria," +
            " tbp.ammount AS monto," +
            " p.codigo_estatal AS codigoEstatal," +
            " p.codigo_federal AS codigoFederal," +
            " p.descripcion," +
            " p.formula_description AS formulaDescripcion," +
            " p.grava_isr AS gravaISR," +
            " p.periodicidad," +
            " p.tipo " +
         " FROM " +
             " public.nomina_motor_tabulador_base_con_plan tbp " +
         " JOIN " +
             " public.nomina_motor_percepciones p ON tbp.percepcion_id = p.id  " +
         " WHERE " +
             " tbp.percepcion_id is not null   " +
         " AND "+
             " tbp.categoria_id =  :idCategoria  " +
         " AND " +
              " tbp.cve_fed_id = :idClaveFed " +
         " AND " +
             " tbp.puesto_id = :idPuesto " +
         " AND " +
             " p.tipo in(:tiposConcepto) "
        , nativeQuery = true)
     List<PercepcionesTabuladorBaseConPlanProjection> listarPercepcionesPorFiltro(
         @Param("idCategoria") Long idCategoria,
         @Param("idClaveFed") Long idClaveFed,
         @Param("idPuesto") Long idPuesto,
         @Param("tiposConcepto") List<String> tiposConcepto
         );
}

package rh.core.persistence.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCatPuestosDTO;
import rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos.DatosCategoriaDTO;
import rh.core.persistence.model.NominaMotorCatPuestoEntity;


public interface NominaMotorCatPuestoRepository extends JpaRepository<NominaMotorCatPuestoEntity, String> {

    NominaMotorCatPuestoEntity findByPuestoId(Integer id);

    @Query(value = 
       "SELECT " +
		   " tp.id, " +
           " tp.puesto_id," +
           " tp.clave_federal_id," +
           " tp.categoria_id," +
           " tp.nivel," +
           " tp.modelo_id," +
           " tp.tipo_nomina " +
        " FROM " +
            " nomina_motor_cat_puesto tp " +
        " WHERE " +
            " (:cat_name IS NULL OR tp.categoria_id = (select id from nomina_motor_categorias_cat where categoria_name = :cat_name)  ) " +
        " AND " +
             " (:cve_fed IS NULL OR tp.clave_federal_id = (select id from nomina_motor_clave_federal_cat  where cvefed= :cve_fed) ) " +
        " AND " + 
            " (:puesto_name IS NULL OR tp.puesto_id = (select id from nomina_motor_puestos_cat  where puesto_name = :puesto_name) ) "

       , nativeQuery = true)
    List<NominaMotorCatPuestoEntity> listarCatPuesto(
        @Param("cat_name") String cat_name,
        @Param("cve_fed") String cve_fed,
        @Param("puesto_name") String puesto_name
        );
    
    @Query(value = 
       "SELECT " +
		   " tp.id, " +
           " tp.puesto_id," +
           " tp.clave_federal_id," +
           " tp.categoria_id," +
           " tp.nivel," +
           " tp.modelo_id," +
           " tp.tipo_nomina " +
        " FROM " +
            " nomina_motor_cat_puesto tp " +
        " WHERE " +
            " (:cat_name IS NULL OR tp.categoria_id = (select id from nomina_motor_categorias_cat where categoria_name = :cat_name)  ) " +
        " AND " +
             " (:cve_fed IS NULL OR tp.clave_federal_id = (select id from nomina_motor_clave_federal_cat  where cvefed= :cve_fed) ) " +
        " AND " + 
            " (:puesto_name IS NULL OR tp.puesto_id = (select id from nomina_motor_puestos_cat  where puesto_name = :puesto_name) ) "

       , nativeQuery = true)
    Optional<NominaMotorCatPuestoEntity> getCatPuesto(
        @Param("cat_name") String cat_name,
        @Param("cve_fed") String cve_fed,
        @Param("puesto_name") String puesto_name
        );    

    @Query(value = 
       "SELECT " +
		   " tp.id, " +
           " tp.puesto_id," +
           " tp.clave_federal_id," +
           " tp.categoria_id," +
           " tp.nivel," +
           " tp.modelo_id" +
        " FROM " +
            " nomina_motor_cat_puesto tp " +
        " WHERE " +
             " (:cve_fed IS NULL OR tp.clave_federal_id = (select id from nomina_motor_clave_federal_cat  where cvefed= :cve_fed) ) " +
        " AND " + 
            " (:puesto_name IS NULL OR tp.puesto_id = (select id from nomina_motor_puestos_cat  where puesto_name = :puesto_name) ) "

       , nativeQuery = true)
    List<NominaMotorCatPuestoEntity> listarCatPuestoByCvFedPuesto(
        @Param("cve_fed") String cve_fed,
        @Param("puesto_name") String puesto_name
        );

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value="insert into nomina_motor_cat_puesto (puesto_id,clave_federal_id,categoria_id) "+
        "values("+
        "(select id from nomina_motor_puestos_cat  where puesto_name = :puesto_name) , "+
        "(select id from nomina_motor_clave_federal_cat  where cvefed= :cve_fed), "+
        " (select id from nomina_motor_categorias_cat where categoria_name = :cat_name) "+
        " )" 
        )
    int insertCatPuesto(  @Param("cat_name") String cat_name,
    @Param("cve_fed") String cve_fed,
    @Param("puesto_name") String puesto_name
    );    


    @Transactional
    @Modifying
    @Query(nativeQuery = true, value="insert into nomina_motor_cat_puesto (puesto_id,clave_federal_id,categoria_id) "+
        "values("+
        "(select id from nomina_motor_puestos_cat  where puesto_name = :puesto_name) , "+
        "(select id from nomina_motor_clave_federal_cat  where cvefed= :cve_fed), "+
        " :cat_name "+
        " )" 
        )
    int insertCatPuesto2(  @Param("cat_name") Integer cat_name,
    @Param("cve_fed") String cve_fed,
    @Param("puesto_name") String puesto_name
    );    

     Optional<NominaMotorCatPuestoEntity> findById(Long id);

    @Query(value = 
       "SELECT " +
		   " tp.id AS catPuestoId, " +
           " tp.puesto_id AS puestoId," +
           " tp.clave_federal_id AS claveFederalId," +
           " tp.categoria_id AS categoriaId," +
           " ccat.categoria_name AS categoriaName," +
           " cfed.cvefed AS cvefed," +
           " pcat.puesto_name AS puestoName " +
        " FROM " +
            " nomina_motor_cat_puesto tp " +
        " INNER JOIN  nomina_motor_categorias_cat  ccat ON tp.categoria_id =  ccat.id  " +
        " INNER JOIN  nomina_motor_clave_federal_cat  cfed ON tp.clave_federal_id =  cfed.id  " +
        " INNER JOIN  nomina_motor_puestos_cat  pcat ON tp.puesto_id =  pcat.id  " +
        " WHERE " + 
            "  cfed.cvefed = :cve_fed "

       , nativeQuery = true)
    List<DatosCatPuestosDTO> getCatPuestoByCveFed( @Param("cve_fed") String cve_fed );


    @Query(value = 
       "SELECT " +
		   " tp.id AS catPuestoId, " +
           " tp.puesto_id AS puestoId," +
           " tp.clave_federal_id AS claveFederalId," +
           " tp.categoria_id AS categoriaId," +
           " ccat.categoria_name AS categoriaName," +
           " cfed.cvefed AS cvefed," +
           " pcat.puesto_name AS puestoName, " +
           " tp.modelo_id AS modeloId," +
           " cmod.nombre AS modelo," +
           " cmod.sub_nombre AS subModelo" +
        " FROM " +
            " nomina_motor_cat_puesto tp " +
        " INNER JOIN  nomina_motor_categorias_cat  ccat ON tp.categoria_id =  ccat.id  " +
        " INNER JOIN  nomina_motor_clave_federal_cat  cfed ON tp.clave_federal_id =  cfed.id  " +
        " INNER JOIN  nomina_motor_puestos_cat  pcat ON tp.puesto_id =  pcat.id  " +
        " INNER JOIN  nomina_motor_cat_modelo  cmod ON tp.modelo_id =  cmod.id  " +
        " WHERE " + 
            "  tp.id = :id "

       , nativeQuery = true)
    DatosCatPuestosDTO getCatPuestoById( @Param("id") Long id );


    @Query(value =
        "SELECT " +
            " tp.id AS catPuestoId, " +
            " tp.puesto_id AS puestoId," +
            " tp.clave_federal_id AS claveFederalId," +
            " tp.categoria_id AS categoriaId," +
            " ccat.categoria_name AS categoriaName," +
            " cfed.cvefed AS cvefed," +
            " pcat.puesto_name AS puestoName, " +
            " tp.modelo_id AS modeloId," +
            " cmod.nombre AS modelo," +
            " cmod.sub_nombre AS subModelo" +
            " FROM " +
            " nomina_motor_cat_puesto tp " +
            " INNER JOIN  nomina_motor_categorias_cat  ccat ON tp.categoria_id =  ccat.id  " +
            " INNER JOIN  nomina_motor_clave_federal_cat  cfed ON tp.clave_federal_id =  cfed.id  " +
            " INNER JOIN  nomina_motor_puestos_cat  pcat ON tp.puesto_id =  pcat.id  " +
            " LEFT JOIN  nomina_motor_cat_modelo  cmod ON tp.modelo_id =  cmod.id  " +
            " WHERE " +
            "  cfed.cvefed = :cve_fed and " +
            " pcat.puesto_name = :puesto and " +
            " ccat.categoria_name = :catName"

        , nativeQuery = true)
    List<DatosCatPuestosDTO> getCatPuestoByCveFedAndPuestoAndCat( @Param("cve_fed") String cve_fed,
                                                            @Param("puesto") String puesto,
                                                            @Param("catName") String catName);


    @Query(value = 
       "SELECT " +
           " tp.id AS categoriaId," +
           " tp.categoria_name AS categoriaName" +
        " FROM " +
            " nomina_motor_categorias_cat  tp " +
        " INNER JOIN nomina_motor_cat_puesto ccat ON tp.id =  ccat.categoria_id   " +
        " INNER JOIN  nomina_motor_clave_federal_cat  cfed ON ccat.clave_federal_id =  cfed.id  " +
        " INNER JOIN  nomina_motor_puestos_cat  pcat ON ccat.puesto_id = pcat.id  " +
        " WHERE " + 
            "  cfed.cvefed = :cve_fed AND pcat.id = :puestoId "

       , nativeQuery = true)
    List<DatosCategoriaDTO> getCatPuestoByCveFed( @Param("cve_fed") String cve_fed,  @Param("puestoId") Integer puestoId );


    Optional<NominaMotorCatPuestoEntity> findByClaveFederalIdAndPuestoIdAndCategoriaId(Long idCvFed, Long idPuesto, Long idCategoria);

}
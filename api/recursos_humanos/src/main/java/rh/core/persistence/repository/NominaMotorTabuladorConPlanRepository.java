package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.NominaMotorTabuladorBaseConPlan;
import java.util.List;
import java.util.Optional;

@Repository
public interface NominaMotorTabuladorConPlanRepository
        extends JpaRepository<NominaMotorTabuladorBaseConPlan, Integer> {

    Optional<List<NominaMotorTabuladorBaseConPlan>> findByPuestoConcat(String puestoConcat);

    @Query(value = 
       "SELECT " +
           " id, " +
		   " puesto_concat, " +
           " tipo_nomina_id, "   +
           " ammount," +
           " puesto_id," +
           " cve_fed_id," +
           " categoria_id," +
           " percepcion_id," +
           " tipo_tabulado_id " +
        " FROM " +
            " nomina_motor_tabulador_base_con_plan  " +
        " WHERE " +
            "categoria_id = :categoria_id " +
        " AND " +
             " cve_fed_id= :cve_fed_id  " +
        " AND " + 
            " puesto_id = :puesto_id "+
        " AND " + 
            " percepcion_id = :percepcion_id " +
               " AND " +
               " tipo_tabulado_id  = :tipo_plan"

       , nativeQuery = true)
    Optional<NominaMotorTabuladorBaseConPlan> getTbaulador(
        @Param("categoria_id") Long categoria_id,
        @Param("cve_fed_id") Long cve_fed_id,
        @Param("puesto_id") Long puesto_id,
        @Param("percepcion_id") Long percepcion_id,
        @Param("tipo_plan") Long tipo_plan
        );

    List<NominaMotorTabuladorBaseConPlan> findByPkTipoTabuladorId(Integer tipoTabuladorId);

    List<NominaMotorTabuladorBaseConPlan> findByTipoNominaId(Integer tipoNominaId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE NominaMotorTabuladorBaseConPlan n SET n.ammount = :ammount WHERE n.id = :id")
    int updateAmmountById(@Param("id") Integer id, @Param("ammount") Double ammount);

}

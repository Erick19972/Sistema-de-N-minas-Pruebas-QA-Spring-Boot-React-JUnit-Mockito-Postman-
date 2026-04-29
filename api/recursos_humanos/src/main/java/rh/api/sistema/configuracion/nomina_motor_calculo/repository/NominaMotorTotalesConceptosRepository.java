package rh.api.sistema.configuracion.nomina_motor_calculo.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesConceptosEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.TotalesAgrupadosDTO;

public interface NominaMotorTotalesConceptosRepository extends JpaRepository<NominaMotorTotalesConceptosEntity, Long>, 
        QuerydslPredicateExecutor<NominaMotorTotalesConceptosEntity>  {

    @Query("SELECT new rh.api.sistema.configuracion.nomina_motor_calculo.dto.TotalesAgrupadosDTO(" +
       "c.claveEstatal, c.tipoConcepto, SUM(c.monto)) " +
       "FROM NominaMotorTotalesConceptosEntity c " +
       "JOIN c.totalesNomina t " +
       "WHERE t.jobId = :jobId " +
       "GROUP BY c.claveEstatal, c.tipoConcepto "
       )
    List<TotalesAgrupadosDTO> findTotalsGroupedByCveEstatal(@Param("jobId") String jobId);

    @Modifying
    @Query("UPDATE NominaMotorTotalesConceptosEntity c SET c.status = :status WHERE c.id = :id")
    int updateStatusById(@Param("id") Long id, @Param("status") NominaStatus status);

    @Modifying
    @Query("UPDATE NominaMotorTotalesConceptosEntity c SET c.status = :status WHERE c.id IN :ids")
    int updateStatusByIdIn(@Param("ids") Collection<Long> ids, @Param("status") NominaStatus status);

    @Modifying
    @Query("UPDATE NominaMotorTotalesConceptosEntity t SET t.status = :status WHERE t.jobId = :jobId")
    int updateStatusByJobId(@Param("jobId") String jobId, @Param("status") NominaStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE NominaMotorTotalesConceptosEntity t  WHERE t.jobId = :jobId")
    int deleteByJobId(@Param("jobId") String jobId);
}

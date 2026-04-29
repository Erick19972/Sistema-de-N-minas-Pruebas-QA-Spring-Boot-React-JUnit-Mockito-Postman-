package rh.api.sistema.configuracion.nomina_motor_calculo.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesEntity;

public interface NominaMotorTotalesRepository extends JpaRepository<NominaMotorTotalesEntity, Long>,
            QuerydslPredicateExecutor<NominaMotorTotalesEntity> {

    List<NominaMotorTotalesEntity> findByJobIdAndEmpleadoIdAndPlazaId(String jobId, Long empleadoId, Long plazaId);
    
    @Query("SELECT DISTINCT n FROM NominaMotorTotalesEntity n " +
           "LEFT JOIN FETCH n.conceptos WHERE n.jobId = :jobId")
    List<NominaMotorTotalesEntity> findByJobId(String jobId);

    @Modifying
    @Query("UPDATE NominaMotorTotalesEntity t SET t.status = :status WHERE t.id = :id")
    int updateStatusById(@Param("id") Long id, @Param("status") NominaStatus status);

    @Modifying
    @Query("UPDATE NominaMotorTotalesEntity t SET t.status = :status WHERE t.id IN :ids")
    int updateStatusByIdIn(@Param("ids") Collection<Long> ids, @Param("status") NominaStatus status);

    @Modifying
    @Query("UPDATE NominaMotorTotalesEntity t SET t.status = :status WHERE t.jobId = :jobId")
    int updateStatusByJobId(@Param("jobId") String jobId, @Param("status") NominaStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE NominaMotorTotalesEntity t WHERE t.jobId = :jobId")
    int deleteByJobId(@Param("jobId") String jobId);

}

package rh.api.sistema.configuracion.nomina_motor_calculo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import jakarta.transaction.Transactional;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorSubJobStatusEntity;

public interface NominaMotorSubJobStatusRepository extends JpaRepository<NominaMotorSubJobStatusEntity, String> {
    List<NominaMotorSubJobStatusEntity> findByJobId(String jobId);

    @Modifying
    @Transactional
    @Query("DELETE FROM NominaMotorSubJobStatusEntity s WHERE s.jobId = :jobId")
    void deleteByJobId(String jobId);
}

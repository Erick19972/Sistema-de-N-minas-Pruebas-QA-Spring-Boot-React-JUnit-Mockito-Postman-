package rh.api.sistema.configuracion.nomina_motor_calculo.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.transaction.Transactional;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorJobEmpleadoEntity;

public interface NominaMotorJobEmpleadoRepository extends JpaRepository<NominaMotorJobEmpleadoEntity, Long> {
    List<NominaMotorJobEmpleadoEntity> findByJobId(String jobId);

    int countByJobId(String jobId);

    Page<NominaMotorJobEmpleadoEntity> findByJobId(String jobId, Pageable pageable);
    
    @Transactional
    void deleteByJobId(String jobId);
}

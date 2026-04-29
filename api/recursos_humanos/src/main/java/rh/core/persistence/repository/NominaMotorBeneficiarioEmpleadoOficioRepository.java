package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.NominaMotorBeneficiarioEmpleadoOficioEntity;

@Repository
public interface NominaMotorBeneficiarioEmpleadoOficioRepository extends JpaRepository<NominaMotorBeneficiarioEmpleadoOficioEntity, Long> {
   
    List<NominaMotorBeneficiarioEmpleadoOficioEntity> findAllByEmpleadoPorOficioId(Long empleadoPorOficioId);

 
}

package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.NominaMotorEmpleadoOficio;

import java.util.List;

@Repository
public interface NominaMotorEmpleadoOficioRepository
          extends JpaRepository<NominaMotorEmpleadoOficio, Long>, JpaSpecificationExecutor<NominaMotorEmpleadoOficio> {

     List<NominaMotorEmpleadoOficio> findAllByEmpleadoId_IdNumeroEmpleado(Integer empleadoId);

}

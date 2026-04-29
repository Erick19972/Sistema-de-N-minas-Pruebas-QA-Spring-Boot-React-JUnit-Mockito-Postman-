package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.NominaMotorPensionAlimenticia;

import java.util.List;

@Repository
public interface NominaMotorPensionAlimenticiaRepository extends JpaRepository<NominaMotorPensionAlimenticia, Integer> {

    // Consulta por ID de empleado
    List<NominaMotorPensionAlimenticia> findByEmpleadoId(Integer empleadoId);
}

package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaMotorTabuladorBaseConPlan;
import rh.core.persistence.model.TabuladorPK;

public interface NominaMotorTabuladorBaseRepository extends JpaRepository<NominaMotorTabuladorBaseConPlan, TabuladorPK> {
}

package rh.api.sistema.configuracion.nomina_motor_calculo.nomina_motor_concepto_regla;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaMotorConceptoRegla;
import org.springframework.stereotype.Repository;

@Repository
public interface NominaMotorConceptoReglaRepositoryExt extends JpaRepository<NominaMotorConceptoRegla, Integer> {
    // Puedes agregar métodos personalizados aquí si lo necesitas
}
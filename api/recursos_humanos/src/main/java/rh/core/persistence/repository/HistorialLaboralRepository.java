package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.HistorialLaboralEntity;
import java.util.List;

public interface HistorialLaboralRepository extends JpaRepository<HistorialLaboralEntity, Integer> {
    List<HistorialLaboralEntity> findByEmpleado_IdNumeroEmpleado(Integer id);

}

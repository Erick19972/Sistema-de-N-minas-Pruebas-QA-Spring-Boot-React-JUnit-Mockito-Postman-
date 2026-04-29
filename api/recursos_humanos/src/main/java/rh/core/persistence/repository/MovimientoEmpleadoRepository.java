package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.MovimientoEmpleadoEntity;
import java.util.List;

public interface MovimientoEmpleadoRepository extends JpaRepository<MovimientoEmpleadoEntity, Integer> {
    List<MovimientoEmpleadoEntity> findByIdNumeroEmpleado(Integer idNumeroEmpleado);
}

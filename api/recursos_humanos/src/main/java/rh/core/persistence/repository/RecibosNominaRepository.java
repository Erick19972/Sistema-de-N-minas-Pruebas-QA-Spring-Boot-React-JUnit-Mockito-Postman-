package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.RecibosNominaEntity;

import java.util.Date;
import java.util.List;

@Repository
public interface RecibosNominaRepository extends JpaRepository<RecibosNominaEntity, Integer> {
    List<RecibosNominaEntity> findByFechaPagoBetween(Date fechaDesde, Date fechaHasta);
}

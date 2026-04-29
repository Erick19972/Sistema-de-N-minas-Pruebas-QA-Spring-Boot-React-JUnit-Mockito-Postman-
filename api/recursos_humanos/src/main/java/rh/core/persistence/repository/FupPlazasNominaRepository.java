package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.FupPlazasNomina;

import java.util.List;

@Repository
public interface FupPlazasNominaRepository extends JpaRepository<FupPlazasNomina,Long> {

    List<FupPlazasNomina> findAllByFupId(Long fup_id);

}

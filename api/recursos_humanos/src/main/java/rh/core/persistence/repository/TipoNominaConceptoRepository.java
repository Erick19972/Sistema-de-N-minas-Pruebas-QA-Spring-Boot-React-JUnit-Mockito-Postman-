package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TipoNominaConceptoEntity;

@Repository
public interface TipoNominaConceptoRepository extends JpaRepository<TipoNominaConceptoEntity, Long> {
    List<TipoNominaConceptoEntity> findByTipoNomina_Id(Long tipoNominaId);

    void deleteByTipoNomina_Id(Integer tipoNominaId);

}
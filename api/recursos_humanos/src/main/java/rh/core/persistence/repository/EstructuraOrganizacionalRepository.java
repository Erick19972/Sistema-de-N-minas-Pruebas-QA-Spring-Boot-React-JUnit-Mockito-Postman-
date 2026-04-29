package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.EstructuraOrganizacionalEntity;

import java.util.List;

@Repository
public interface EstructuraOrganizacionalRepository extends JpaRepository<EstructuraOrganizacionalEntity, Long> {

    EstructuraOrganizacionalEntity findByTipo(String tipo);

    List<EstructuraOrganizacionalEntity> findAllByTipo(String tipo);
}

package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.SupervisionEntity;

@Repository
public interface SupervisionRepository extends JpaRepository<SupervisionEntity, Long> {
    List<SupervisionEntity> findByIdRegion(Long idRegion);
}

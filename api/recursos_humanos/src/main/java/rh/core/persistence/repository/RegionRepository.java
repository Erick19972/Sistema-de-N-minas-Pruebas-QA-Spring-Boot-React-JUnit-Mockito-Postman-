package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import rh.core.persistence.model.RegionEntity;

public interface RegionRepository extends JpaRepository<RegionEntity, Integer> {

    List<RegionEntity> findByOficinasCentralesId(Integer oficinasCentralesId);
}

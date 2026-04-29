package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.ImagenesSistemaEntity;

@Repository
public interface ImagenesSistemaRepository extends JpaRepository<ImagenesSistemaEntity, Integer> {

    List<ImagenesSistemaEntity> findByHabilitadoTrue();
}

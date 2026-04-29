package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaTiposJornadaEntity;

import java.util.List;

public interface NominaTiposJornadaRepository extends JpaRepository<NominaTiposJornadaEntity, Integer> {

    List<NominaTiposJornadaEntity> findAllById(Long Id);

}

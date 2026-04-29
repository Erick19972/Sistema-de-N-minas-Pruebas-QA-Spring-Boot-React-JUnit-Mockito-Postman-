package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaTiposHoraEntity;

import java.util.List;

public interface NominaTiposHoraRepository extends JpaRepository<NominaTiposHoraEntity, Integer> {

    List<NominaTiposHoraEntity> findAllById(Long Id);

}

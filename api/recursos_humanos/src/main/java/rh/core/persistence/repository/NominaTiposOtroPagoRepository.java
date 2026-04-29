package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaTiposOtroPagoEntity;

import java.util.List;

public interface NominaTiposOtroPagoRepository extends JpaRepository<NominaTiposOtroPagoEntity, Integer> {

    List<NominaTiposOtroPagoEntity> findAllById(Long Id);

}

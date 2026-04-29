package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TipoUsoImagenesSistemaEntity;

@Repository
public interface TipoUsoImagenesSistemaRepository extends JpaRepository<TipoUsoImagenesSistemaEntity, Integer> {
}

package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TEFiliacionEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface TEFiliacionRepository extends JpaRepository<TEFiliacionEntity, String> {

    // Para obtener uno solo (uso común)
    Optional<TEFiliacionEntity> findByRfc(String rfc);

    // Renombrado para evitar conflicto
    List<TEFiliacionEntity> findAllByRfc(String rfc);

    Optional<TEFiliacionEntity> findByCurp(String curp);

    Optional<TEFiliacionEntity> findById(Integer id);

}

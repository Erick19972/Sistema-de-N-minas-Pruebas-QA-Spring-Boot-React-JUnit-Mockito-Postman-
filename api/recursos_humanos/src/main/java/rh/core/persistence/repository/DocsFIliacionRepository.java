package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.DocsFiliacionEntity;
import java.util.Optional;

@Repository
public interface DocsFIliacionRepository extends JpaRepository<DocsFiliacionEntity, String> {
    Optional<DocsFiliacionEntity> findByRfc(String rfc);
}

package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.NivelMaximoEstudiosEntity;

import java.util.Optional;

@Repository
public interface NivelMaximoEstudiosRepository extends JpaRepository<NivelMaximoEstudiosEntity, String> {
}

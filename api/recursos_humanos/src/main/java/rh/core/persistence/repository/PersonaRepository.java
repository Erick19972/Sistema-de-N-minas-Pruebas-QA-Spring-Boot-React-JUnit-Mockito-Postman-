package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.PersonaEntity;

public interface PersonaRepository extends JpaRepository<PersonaEntity, Integer> {
    
    Optional<PersonaEntity> findByRfc(String rfc);
}

package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.ContactoEntity;

public interface ContactoRepository extends JpaRepository<ContactoEntity, Integer> {
}

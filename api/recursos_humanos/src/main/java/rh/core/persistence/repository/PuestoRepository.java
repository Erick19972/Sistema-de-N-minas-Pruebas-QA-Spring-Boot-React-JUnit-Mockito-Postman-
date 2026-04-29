package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.PuestoEntity;

public interface PuestoRepository extends JpaRepository<PuestoEntity, Integer> { }

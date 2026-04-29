package rh.core.persistence.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import rh.core.persistence.model.ArchivoEntity;

import java.util.UUID;

public interface ArchivoRepository extends JpaRepository<ArchivoEntity, UUID> {

    ArchivoEntity findByidArchivo(UUID idArchivo);
}
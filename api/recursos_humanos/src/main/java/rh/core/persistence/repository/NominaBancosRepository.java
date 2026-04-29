package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rh.core.persistence.model.NominaBancosEntity;

import java.util.List;
import java.util.Optional;

public interface NominaBancosRepository extends JpaRepository<NominaBancosEntity, Integer> {

    List<NominaBancosEntity> findAll();

    List<NominaBancosEntity> findByNombreRazonSocial(String nombreRazon);

    @Query("SELECT c FROM NominaBancosEntity c  WHERE descripcion IS NULL OR c.descripcion LIKE :nomBanco")
    Optional<NominaBancosEntity> findByLikeBanco( @Param("nomBanco") String nomBanco);

}

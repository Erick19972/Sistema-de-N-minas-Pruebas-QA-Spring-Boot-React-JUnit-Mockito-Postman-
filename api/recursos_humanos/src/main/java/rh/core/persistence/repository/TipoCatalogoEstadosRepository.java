package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TipoCatalogoEstadosEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface TipoCatalogoEstadosRepository extends JpaRepository<TipoCatalogoEstadosEntity, Integer> {

    
    @Query(value="select e from TipoCatalogoEstadosEntity e")
    Optional<List<TipoCatalogoEstadosEntity>> getAllEstados();

    @Query(value="select e from TipoCatalogoEstadosEntity e where e.id = ?1")
    Optional<TipoCatalogoEstadosEntity> getEstadoById(Integer estadoId);

}

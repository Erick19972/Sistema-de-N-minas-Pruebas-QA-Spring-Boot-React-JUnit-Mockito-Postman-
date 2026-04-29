package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TipoCatalogoMunicipiosEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface TipoCatalogoMunicipiosRepository extends JpaRepository<TipoCatalogoMunicipiosEntity, Integer> {


    @Query(value="select m from TipoCatalogoMunicipiosEntity m where m.estado.id = :estadoId")
    Optional<List<TipoCatalogoMunicipiosEntity>> getMunicipiosByEstadoId(@Param("estadoId") Integer estadoId);

    @Query(value="select m from TipoCatalogoMunicipiosEntity m where m.id = :municipioId and m.estado.id = :estadoId")
    Optional<TipoCatalogoMunicipiosEntity> getMunicipiosById(@Param("estadoId")Integer estadoId, @Param("municipioId") Integer municipioId);



}

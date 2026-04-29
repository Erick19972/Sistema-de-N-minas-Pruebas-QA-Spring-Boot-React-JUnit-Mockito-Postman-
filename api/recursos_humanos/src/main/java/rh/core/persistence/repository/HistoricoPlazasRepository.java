package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.HistoricoPlazas;

import java.util.List;

@Repository
public interface HistoricoPlazasRepository extends JpaRepository<HistoricoPlazas, Long> {

    List<HistoricoPlazas> findByPlazaId( Long plazaId );

    @Query( "select hp from HistoricoPlazas hp where hp.plaza.id = :plazaId order by hp.fechaInicio desc limit 1" )
    HistoricoPlazas getLastRegisterByPlazaId(@Param("plazaId") Long plazaId);

}

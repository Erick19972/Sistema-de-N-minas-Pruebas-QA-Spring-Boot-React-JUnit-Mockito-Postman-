package rh.core.persistence.repository;

import rh.core.persistence.model.TipoDocumentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TipoDocumentoRepository extends JpaRepository<TipoDocumentoEntity, Integer> {

    @Query("SELECT t FROM TipoDocumentoEntity t WHERE " +
            "(:tipoCargaId IS NULL OR t.tipoCargaId = :tipoCargaId) AND " +
            "(:tipoTramiteId IS NULL OR t.tipoTramiteId = :tipoTramiteId) AND " +
            "(:tipoCargaId IS NULL AND :tipoTramiteId IS NULL OR t.habilitado = true)")
    List<TipoDocumentoEntity> findByFiltros(Integer tipoCargaId, Integer tipoTramiteId);


    @Query("SELECT t FROM TipoDocumentoEntity t WHERE " +
            "t.tipoAutorizacionId=3 AND t.habilitado = true")
    List<TipoDocumentoEntity> findFirmaElectronica();
}


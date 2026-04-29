package rh.core.persistence.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.FolioEntity;

@Repository
public interface FolioRepository extends JpaRepository<FolioEntity, Long> {

  Optional<FolioEntity> findTopByIdTipoFolioOrderByIdConsecutivoDesc(Long idTipoFolio);

  Optional<FolioEntity> findTopByIdTipoFolioAndAnioOrderByIdConsecutivoDesc(Long idTipoFolio, Integer anio);

  Page<FolioEntity> findByIdTipoFolio(Long tipoId, Pageable pageable);

  @Query(value = """
      SELECT *
      FROM folio f
      WHERE f.id_tipo_folio = :tipoId
      ORDER BY f.id DESC
      LIMIT 1
      """, nativeQuery = true)
  FolioEntity findLastFolio(@Param("tipoId") Long tipoId);


    @Query(value = """
      SELECT id
      FROM folio
      WHERE id_tipo_folio = :tipoId
      ORDER BY id_consecutivo DESC, id DESC
      LIMIT :n
      """, nativeQuery = true)
  List<Long> findLastNIdsByTipo(@Param("tipoId") Long tipoId, @Param("n") int n);

  @Modifying
  @Query(value = """
      WITH victimas AS (
        SELECT id
        FROM folio
        WHERE id_tipo_folio = :tipoId
        ORDER BY id_consecutivo DESC, id DESC
        LIMIT :n
      )
      DELETE FROM folio f
      USING victimas v
      WHERE f.id = v.id
      """, nativeQuery = true)
  int deleteLastNByTipo(@Param("tipoId") Long tipoId, @Param("n") int n);
}


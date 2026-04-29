package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import rh.core.persistence.model.TipoMovimientoEntity;

public interface TipoMovimientoRepository extends JpaRepository<TipoMovimientoEntity, String> {

  @Transactional
    @Modifying
    @Query( nativeQuery = true, value = "Delete from tipo_movimiento_fup m where m.fup_id = :fupId and m.id_tipo_movimiento_fup = :movimientoId")
    void deleteByIdAndFupId(@Param("fupId") Integer fupId, @Param("movimientoId") Integer movimientoId);

}

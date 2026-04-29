package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.MovimientosFupEntity;

import java.util.List;

public interface MovimientosFupRepository extends JpaRepository<MovimientosFupEntity, Long> {

    List<MovimientosFupEntity> findAllByFupId(Long fupId);

    @Transactional
    @Modifying
    @Query( nativeQuery = true, value = "Delete from movimientos_fup m where m.fup_id = :fupId and m.id_movimientos = :movimientoId")
    void deleteByIdAndFupId(@Param("fupId") Integer fupId, @Param("movimientoId") Integer movimientoId);

}

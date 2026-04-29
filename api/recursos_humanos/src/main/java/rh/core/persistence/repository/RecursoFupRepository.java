package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import rh.core.persistence.model.RecursoFupEntity;

import java.util.List;

public interface RecursoFupRepository extends JpaRepository<RecursoFupEntity, Integer> {

    List<RecursoFupEntity> findAllByFupId(Long fupId);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = "Delete from recurso_fup r where r.fup_id = :fupId and r.id_recurso = :recursoId")
    void deleteByIdAndFupId(@Param("fupId") Integer fupId, @Param("recursoId") Integer recursoId);

}

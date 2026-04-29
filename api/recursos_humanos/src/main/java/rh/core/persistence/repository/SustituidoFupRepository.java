package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import rh.core.persistence.model.SustituidoFupEntity;

import java.util.List;

public interface SustituidoFupRepository extends JpaRepository<SustituidoFupEntity, Integer> {

    List<SustituidoFupEntity> findAllByFupId(Long fupId);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = "Delete from sustituido_fup s where s.fup_id = :fupId and s.id_sustituido = :sustituidoId")
    void deleteByIdAndFupId(@Param("fupId") Integer fupId, @Param("sustituidoId") Integer sustituidoId);

}

package rh.core.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.PeriodosEntity;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface PeriodoRepository extends JpaRepository<PeriodosEntity, Integer> {

    Optional<PeriodosEntity> findByIsActualTrue();

    Optional<PeriodosEntity> findByPeriodo(String periodo);

    Optional<PeriodosEntity> findTopByOrderByIdDesc();

    @Modifying
    @Query("update PeriodosEntity p set p.isActual = false where p.isActual = true")
    void clearActual();

    Page<PeriodosEntity> findAll(Pageable pageable);

    Page<PeriodosEntity> findByPeriodoBetween(String desde, String hasta, Pageable pageable);

    @Query("""
           select p from PeriodosEntity p
           where p.fechaInicio <= :hasta and p.fechaFin >= :desde
           """)
    Page<PeriodosEntity> buscarPorTraslapeFechas(@Param("desde") LocalDate desde,
                                                 @Param("hasta") LocalDate hasta,
                                                 Pageable pageable);
}

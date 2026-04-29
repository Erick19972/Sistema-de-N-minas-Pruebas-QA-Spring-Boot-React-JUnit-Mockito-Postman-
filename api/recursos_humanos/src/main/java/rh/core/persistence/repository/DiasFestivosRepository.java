package rh.core.persistence.repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.DiasFestivosEntity;

@Repository
public interface DiasFestivosRepository extends JpaRepository<DiasFestivosEntity, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    Optional<DiasFestivosEntity> findByNombreIgnoreCase(String nombre);

    Optional<DiasFestivosEntity> findByNombreIgnoreCaseAndPeriodo(String nombre, Integer periodo);
    boolean existsByNombreIgnoreCaseAndPeriodo(String nombre, Integer periodo);

    @Query("""
       SELECT d
       FROM DiasFestivosEntity d
       WHERE d.fecha >= COALESCE(:desde, d.fecha)
         AND COALESCE(d.fechaFin, d.fecha) <= COALESCE(:hasta, COALESCE(d.fechaFin, d.fecha))
       ORDER BY d.fecha ASC
       """)
    List<DiasFestivosEntity> buscarPorRango(@Param("desde") Date desde,
                                            @Param("hasta") Date hasta);

    List<DiasFestivosEntity> findByFechaBetween(Date desde, Date hasta);
}

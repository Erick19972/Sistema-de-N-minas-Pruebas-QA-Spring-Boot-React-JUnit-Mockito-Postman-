package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.PermisoLicenciaEntity;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PermisoLicenciaRepository extends JpaRepository<PermisoLicenciaEntity, Long> {
    
    List<PermisoLicenciaEntity> findByEmpleadoIdOrderByFechaSolicitudDesc(Integer empleadoId);
    
    @Query("SELECT p FROM PermisoLicenciaEntity p WHERE " +
           "p.empleadoId = :empleadoId AND " +
           "(:tipo IS NULL OR p.tipoPermiso = :tipo) AND " +
           "(:fechaInicio IS NULL OR p.fechaInicio >= :fechaInicio) AND " +
           "(:fechaFin IS NULL OR p.fechaFin <= :fechaFin) " +
           "ORDER BY p.fechaSolicitud DESC")
    List<PermisoLicenciaEntity> findByFilters(
        @Param("empleadoId") Integer empleadoId,
        @Param("tipo") String tipo,
        @Param("fechaInicio") LocalDate fechaInicio,
        @Param("fechaFin") LocalDate fechaFin
    );
}

package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rh.core.persistence.model.EstadoCivilEntity;

public interface EstadoCivilRepository extends JpaRepository<EstadoCivilEntity, Integer> {

    @Query(value = "SELECT ec.descripcion FROM estado_civil ec "
            + "JOIN empleado e ON ec.id = e.estado_civil_id "
            + "JOIN persona p ON e.id_persona = p.id_persona "
            + "WHERE p.rfc = :rfc", nativeQuery = true)
    String obtenerEstadoCivilPorRFC(@Param("rfc") String rfc);

}

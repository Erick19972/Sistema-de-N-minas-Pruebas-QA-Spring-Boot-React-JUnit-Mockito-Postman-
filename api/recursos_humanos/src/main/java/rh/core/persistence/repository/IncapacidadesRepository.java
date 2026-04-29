package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.IncapacidadesEntity;

import java.util.Date;
import java.util.List;

@Repository
public interface IncapacidadesRepository extends JpaRepository<IncapacidadesEntity, Integer> {

    @Query(nativeQuery = true, value = """
            SELECT id, 
                clave_cct, 
                desde, 
                dias_incapacidad, 
                empleado_interino_id, 
                empleado_titular_id, 
                hasta, 
                numero_serie_incapacidad, 
                puesto_id, 
                puesto_interino_id
            FROM 
                incapacidades i, empleado e
            WHERE
               i.empleado_titular_id = e.id_numero_empleado and
               e.numero_empleado = :numeroEmpleadoTitularId
            """)
    List<IncapacidadesEntity> findAllByEmpleadoTitularId(@Param("numeroEmpleadoTitularId") String numeroEmpleadoTitularId);


    @Query(nativeQuery = true, value = """
            SELECT id, 
                clave_cct, 
                desde, 
                dias_incapacidad, 
                empleado_interino_id, 
                empleado_titular_id, 
                hasta, 
                numero_serie_incapacidad, 
                puesto_id, 
                puesto_interino_id
            FROM 
                incapacidades i, empleado e
            WHERE
               i.empleado_interino_id = e.id_numero_empleado and
               e.numero_empleado = :numeroEmpleadoInterinoId
            """)
    List<IncapacidadesEntity> findAllByEmpleadoInternoId(@Param("numeroEmpleadoInterinoId")String empleadoInternoId);

    List<IncapacidadesEntity> findAllByClaveCCT(String claveCCT);

    List<IncapacidadesEntity> findAllByDesdeBetween(Date inicio, Date fin);

    List<IncapacidadesEntity> findAllByDesdeLessThanEqualAndHastaGreaterThanEqual(Date fin, Date inicio);
}

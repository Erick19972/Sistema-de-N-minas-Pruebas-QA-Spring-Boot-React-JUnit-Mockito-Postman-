package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.NominaMotorEmpladoPlazaFullInfoEntity;

import java.util.List;

@Repository
public interface NominaMotorEmpladoPlazaFullInfoRepository extends JpaRepository<NominaMotorEmpladoPlazaFullInfoEntity,Long> {



    @Query(value="""
                    select ep.*
                    from
                    	empleado e,
                    	nomina_motor_empleado_plazas ep,
                    	tc_cct tc
                    where
                    	e.id_numero_empleado = ep.empleado_id and
                    	ep.centro_trabajo_id = tc.id and
                    	ep.fecha_fin is null and
                    	( :centroTrabajo IS NULL OR tc.clavecct = :centroTrabajo)
                    """, nativeQuery = true)
    List<NominaMotorEmpladoPlazaFullInfoEntity> getEmpleadosPorCentroTrabajo(@Param("centroTrabajo") String centroTrabajo );

}

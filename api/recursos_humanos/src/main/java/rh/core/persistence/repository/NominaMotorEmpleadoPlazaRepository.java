package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.NominaMotorEmpladoPlazaEntity;
import rh.core.persistence.model.TipoCatalogoMunicipiosEntity;


@Repository
public interface NominaMotorEmpleadoPlazaRepository extends JpaRepository<NominaMotorEmpladoPlazaEntity, Long> {

    Optional<List<NominaMotorEmpladoPlazaEntity>> findByPlazaIdAndEmpleadoId(Long idPlaza,Integer idEmpleado);
    
    List<NominaMotorEmpladoPlazaEntity> findAllByEmpleadoId(Integer idEmpleado);

    @Query("select ep from NominaMotorEmpladoPlazaEntity ep where ep.empleadoId = :idEmpleado order by ep.fechaInicio desc limit 1")
    Optional<NominaMotorEmpladoPlazaEntity> findLastByEmpleadoId(@Param("idEmpleado") Integer idEmpleado);

    @Query("select ep from NominaMotorEmpladoPlazaEntity ep where ep.plazaId = :plazaId order by ep.fechaInicio desc limit 1")
    Optional<NominaMotorEmpladoPlazaEntity> findLastByPlazaId(@Param("plazaId") Integer plazaId);

    @Query("select ep from NominaMotorEmpladoPlazaEntity ep where ep.plazaId = :plazaId and ep.empleadoId = :idEmpleado order by ep.fechaInicio desc limit 1")
    Optional<NominaMotorEmpladoPlazaEntity> findLastByPlazaIdAndEmpleadoId( @Param("plazaId")Long idPlaza,@Param("idEmpleado")Integer idEmpleado);
    
}

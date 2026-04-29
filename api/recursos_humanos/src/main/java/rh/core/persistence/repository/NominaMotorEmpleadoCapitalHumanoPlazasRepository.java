package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaDTO;
import rh.api.sistema.configuracion.capital_humano.dtos.DatosCapitalHumanoPlazaProyection;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.DatosPlazaCompletaDTO;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.DatosPlazaCompletaProyection;
import rh.api.sistema.configuracion.plazas.interfaces.PlazaProjection;
import rh.core.persistence.model.NominaMotorEmpleadoCapitalHumanoPlazaEntity;


@Repository
public interface NominaMotorEmpleadoCapitalHumanoPlazasRepository extends JpaRepository<NominaMotorEmpleadoCapitalHumanoPlazaEntity, Long> {

    Optional<NominaMotorEmpleadoCapitalHumanoPlazaEntity> findByCapitalHumanoIdAndEmpleadoId(Long capitalHumanoId,Integer idEmpleado);


    
    
}

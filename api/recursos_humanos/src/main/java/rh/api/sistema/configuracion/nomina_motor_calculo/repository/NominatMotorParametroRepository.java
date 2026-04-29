package rh.api.sistema.configuracion.nomina_motor_calculo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominatMotorParametroEntity;

public interface NominatMotorParametroRepository extends JpaRepository<NominatMotorParametroEntity, Long> {


    Optional<NominatMotorParametroEntity>  findByClave(String clave);

    @Query("SELECT p FROM NominatMotorParametroEntity p " +
       "WHERE :quincena BETWEEN p.desde AND p.hasta")
    List<NominatMotorParametroEntity> findByQuincena(
        @Param("quincena") Integer quincena
    );

}
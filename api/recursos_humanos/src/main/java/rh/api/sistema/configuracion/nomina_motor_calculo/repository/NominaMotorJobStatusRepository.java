package rh.api.sistema.configuracion.nomina_motor_calculo.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.BusinessJobStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorJobStatusEntity;


public interface NominaMotorJobStatusRepository extends JpaRepository<NominaMotorJobStatusEntity, String>{

    Page<NominaMotorJobStatusEntity> findByBusinessJobStatus(Pageable pageable, BusinessJobStatus bussinessStatus );

}

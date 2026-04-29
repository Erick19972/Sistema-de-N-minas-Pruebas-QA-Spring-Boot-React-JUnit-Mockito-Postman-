package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.NominaMotorChequeEntity;

@Repository
public interface NominaMotorChequeRepository extends JpaRepository<NominaMotorChequeEntity, Long> {

    List<NominaMotorChequeEntity> findByJobStatus_JobId(String jobId);

    List<NominaMotorChequeEntity> findByNumeroChequeContaining(String numeroCheque);

    List<NominaMotorChequeEntity> findByJobEmpleado_RfcContaining(String rfc);

    List<NominaMotorChequeEntity> findByJobStatus_NumeroQuincena(Integer numeroQuincena);

    
}
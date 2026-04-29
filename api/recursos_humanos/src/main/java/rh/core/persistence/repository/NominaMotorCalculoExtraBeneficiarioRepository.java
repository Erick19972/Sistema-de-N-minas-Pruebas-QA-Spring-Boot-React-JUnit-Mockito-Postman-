package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rh.core.persistence.model.NominaMotorCalculoExtraBeneficiarioEntity;


public interface NominaMotorCalculoExtraBeneficiarioRepository extends JpaRepository<NominaMotorCalculoExtraBeneficiarioEntity, Long> {

    Optional<NominaMotorCalculoExtraBeneficiarioEntity>  findByBeneficiarioId(Long beneficiarioId);

     Optional<NominaMotorCalculoExtraBeneficiarioEntity>  findByBeneficiarioIdAndTipoCalculoExtra(Long beneficiarioId,Integer tipoCaluloExtra );

}

package rh.core.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.EmpleadoOficioPercepcionDTO;
import rh.core.persistence.model.MotorNominaPercepcionEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface NominaMotorPerceptionRepository extends JpaRepository<MotorNominaPercepcionEntity, Long>,
                JpaSpecificationExecutor<MotorNominaPercepcionEntity> {

        Optional<MotorNominaPercepcionEntity> findByCodigoEstatal(String percepcionCode);

        List<MotorNominaPercepcionEntity> findAllByCodigoEstatal(String codigoEstatal);

        List<MotorNominaPercepcionEntity> findAllByCodigoFederal(String codigoFederal);

        List<MotorNominaPercepcionEntity> findAllByDescripcionContainingIgnoreCase(String descripcion);

        Optional<MotorNominaPercepcionEntity> findByCodigoEstatalAndCodigoFederal(String codeEst, String codFed);

        List<MotorNominaPercepcionEntity> findAllByTipoConcepto(String tipoConcepto);

        List<MotorNominaPercepcionEntity> findAllByTipoConceptoOrderByCodigoEstatal(String tipoConcepto);

        Page<MotorNominaPercepcionEntity> findByCodigoEstatal(String percepcionCode, Pageable pageable);

        Page<MotorNominaPercepcionEntity> findAllByCodigoEstatal(String codigoEstatal, Pageable pageable);

        Page<MotorNominaPercepcionEntity> findAllByCodigoFederal(String codigoFederal, Pageable pageable);

        Page<MotorNominaPercepcionEntity> findAllByDescripcionContainingIgnoreCase(String descripcion,
                        Pageable pageable);

        Page<MotorNominaPercepcionEntity> findByCodigoEstatalAndCodigoFederal(String codeEst, String codFed,
                        Pageable pageable);

        Page<MotorNominaPercepcionEntity> findAllByTipoConcepto(String tipoConcepto, Pageable pageable);

        Page<MotorNominaPercepcionEntity> findAllByTipoConceptoOrderByCodigoEstatal(String tipoConcepto,
                        Pageable pageable);

        List<MotorNominaPercepcionEntity> findAllByCodigoEstatalIn(List<String> codigosEstatal);

        Page<MotorNominaPercepcionEntity> findAllByTipoOrderByCodigoEstatal(String tipo, Pageable pageable);

        @Query("SELECT c FROM MotorNominaPercepcionEntity c " +
                        "WHERE c.tipo <> :tipoCalculo " +
                        "AND (:claveFederal IS NULL OR c.codigoFederal LIKE :claveFederal) " +
                        "AND (:claveEstatal IS NULL OR c.codigoEstatal LIKE :claveEstatal) " +
                        "AND (:descripcion IS NULL OR c.descripcion LIKE :descripcion)")
        List<MotorNominaPercepcionEntity> findByTipoNotVariableAndFilters(
                        @Param("tipoCalculo") String tipoCalculo,
                        @Param("claveFederal") String claveFederal,
                        @Param("claveEstatal") String claveEstatal,
                        @Param("descripcion") String descripcion);

        Optional<MotorNominaPercepcionEntity> findByDescripcionIgnoreCase(String descripcion);

}

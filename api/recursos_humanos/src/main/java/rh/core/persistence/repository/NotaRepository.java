package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NotaEntity;

import java.util.List;

public interface NotaRepository extends JpaRepository<NotaEntity, Integer> {
    List<NotaEntity> findAllByTramiteEmpleadoIdAndTipoNotaId(Integer tramiteEmpleadoId, Integer tipoNotaId);

    List<NotaEntity> findAllByTramiteEmpleadoIdAndTipoNotaIdAndRevisada(
            Integer tramiteEmpleadoId, Integer tipoNotaId, Boolean revisada);

    List<NotaEntity> findAllByIdNumeroEmpleadoAndJobIdAndTipoNotaId(
            Integer idNumeroEmpleado, String jobId, Integer tipoNotaId);

    List<NotaEntity> findAllByJobIdAndTipoNotaId(
            String jobId, Integer tipoNotaId);

    List<NotaEntity> findAllByIdNumeroEmpleadoAndTipoNotaId(Integer idNumeroEmpleado, Integer tipoNotaId);
}

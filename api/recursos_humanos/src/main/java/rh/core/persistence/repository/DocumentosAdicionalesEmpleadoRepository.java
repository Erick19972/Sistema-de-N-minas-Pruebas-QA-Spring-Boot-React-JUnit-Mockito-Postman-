package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import rh.core.persistence.model.DocumentosAdicionalesEmpleadoEntity;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public interface DocumentosAdicionalesEmpleadoRepository
        extends JpaRepository<DocumentosAdicionalesEmpleadoEntity, Integer> {

    List<DocumentosAdicionalesEmpleadoEntity> findByIdNumeroEmpleado(Integer idNumeroEmpleado);

    List<DocumentosAdicionalesEmpleadoEntity> findByTipoDocumentoId(Integer tipoDocumentoId);

    @Query("SELECT d FROM DocumentosAdicionalesEmpleadoEntity d " +
            "WHERE (:desde IS NULL OR d.fechaCarga >= :desde) " +
            "AND   (:hasta IS NULL OR d.fechaCarga <= :hasta)")
    List<DocumentosAdicionalesEmpleadoEntity> findByFechaCargaBetween(Timestamp desde, Timestamp hasta);

    List<DocumentosAdicionalesEmpleadoEntity> findByIdNumeroEmpleadoAndTipoDocumentoId(
            Integer idNumeroEmpleado, Integer tipoDocumentoId);

    Optional<DocumentosAdicionalesEmpleadoEntity>
    findTopByIdNumeroEmpleadoAndTipoDocumentoIdOrderByFechaCargaDesc(
            Integer idNumeroEmpleado, Integer tipoDocumentoId);
}

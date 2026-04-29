package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.NominaMotorTabuladoresEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface NominaMotorTabuladoresRepository extends JpaRepository<NominaMotorTabuladoresEntity, Long>,
        JpaSpecificationExecutor<NominaMotorTabuladoresEntity> {
    List<NominaMotorTabuladoresEntity> findAllByTabuladorNombreId(Integer tabuladorNombreId);

    List<NominaMotorTabuladoresEntity> findAllByTabuladorNombreIdAndPk_TipoTabuladorId(Integer tabuladorNombreId,
            Long tipoTabuladorId);

    @Query("SELECT t FROM NominaMotorTabuladoresEntity t " +
            "JOIN t.tabuladorNombre tt " +
            "WHERE tt.isActual = true " +
            "AND t.pk.cveFedId = :cveId " +
            "AND t.pk.puestoId = :puestoId " +
            "AND t.pk.categoriaId = :categoriaId " +
            "AND t.pk.percepcionId = :percepcionId")
    List<NominaMotorTabuladoresEntity> findTabuladorActualByParams(
            @Param("cveId") Long cveId,
            @Param("puestoId") Long puestoId,
            @Param("categoriaId") Long categoriaId,
            @Param("percepcionId") Long percepcionId);

    @Query("SELECT t FROM NominaMotorTabuladoresEntity t " +
        "JOIN t.tabuladorNombre tt " +
        " WHERE tt.isActual = true " +
        " AND t.tabulador.id = 3" +
        " AND t.pk.cveFedId = :cveId " +
        " AND t.pk.puestoId = :puestoId " +
        " AND t.pk.categoriaId = :categoriaId " +
        " AND t.pk.percepcionId = 1")
    List<NominaMotorTabuladoresEntity> getSueldoTabuladorInterinos(
        @Param("cveId") Long cveId,
        @Param("puestoId") Long puestoId,
        @Param("categoriaId") Long categoriaId);

    List<NominaMotorTabuladoresEntity> findByTabuladorNombreIdAndCveFedIdAndPuestoIdAndCategoriaIdAndPercepcionId(Integer tabuladorNombreId, Long cveFedId,
                                                                                                                  Long puestoId, Long categoriaId, Long percepcionId);

    @Query("SELECT t FROM NominaMotorTabuladoresEntity t " +
        "JOIN t.tabuladorNombre tt " +
        " WHERE tt.isActual = true " +
        " AND t.tabulador.id = 3" +
        " AND t.cveFed.cvefed = :cve " +
        " AND t.puesto.name = :puesto " +
        " AND t.categoria.name = :categoria " +
        " AND t.pk.percepcionId = 1")
    List<NominaMotorTabuladoresEntity> findByTipoTabuladorIdAndCveFedAndPuestoAndCategoriaAndPercepcionId(@Param("cve") String cveFed,
                                                                                                          @Param("puesto") String puesto,
                                                                                                          @Param("categoria") String categoria);


}
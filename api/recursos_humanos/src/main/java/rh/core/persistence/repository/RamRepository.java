package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rh.api.sistema.configuracion.ram.RamDataProjection;
import rh.core.persistence.model.RamEntity;

import java.util.List;

public interface RamRepository extends JpaRepository <RamEntity, Long> {

    @Query(value = "SELECT "
                + " r.id AS id, "
                + " t.nombre AS nombre, "
                + " r.grupos_y_docentes AS gruposYDocentes, "
                + " r.turno AS turno, "
                + " r.minimo AS minimo, "
                + " r.maximo AS maximo "
                + " FROM "
                + " public.ram r "
                + " JOIN "
                + " public.tipo_escuela t ON t.id = r.tipo_escuela_id ", nativeQuery = true)
    List<RamDataProjection> buscarListaRams();

    @Query(value = "SELECT "
            + " r.id AS id, "
            + " t.nombre AS nombre, "
            + " r.grupos_y_docentes AS gruposYDocentes, "
            + " r.turno AS turno, "
            + " r.minimo AS minimo, "
            + " r.maximo AS maximo "
            + " FROM "
            + " public.ram r "
            + " JOIN "
            + " public.tipo_escuela t ON t.id = r.tipo_escuela_id "
            + " WHERE r.id = :id ", nativeQuery = true)
    RamDataProjection buscarRamDataPorId(@Param("id") Long id);
}

package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.api.sistema.configuracion.catalogos.direcciones.ColoniaResponse;
import rh.api.sistema.configuracion.catalogos.direcciones.DTOColonias;
import rh.core.persistence.model.TipoCatalogoColoniasEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface TipoCatalogoColoniasRepository extends JpaRepository<TipoCatalogoColoniasEntity, Integer> {

    @Query(value = """
            SELECT
                te.id AS idEstado,
                te.estado AS nombreEstado,
                c.c_id AS idColonia,
                c.c_nombre AS colonaNombre,
                c.c_tipo_asentamiento AS tipoAsentamiento,
                c.c_municipio AS idMunicipio,
                tm.m_nombre AS nombreMunicipio,
                c.c_codigo_postal AS codigoPostal,
                c.c_localidad AS idLocalidad
            FROM tc_colonias c
            LEFT JOIN tc_municipios tm ON c.c_municipio = tm.m_id
            LEFT JOIN tc_estados te ON tm.m_estado = te.id
            WHERE c.c_municipio = :municipioId
            AND te.id = :estadoId
            """, nativeQuery = true)
    List<DTOColonias> getColoniasByEstadoId(
            @Param("estadoId") Integer estadoId,
            @Param("municipioId") Integer municipioId);

    @Query(value = "select c from TipoCatalogoColoniasEntity c where c.id = :coloniaId and c.municipio = :municipioId")
    Optional<TipoCatalogoColoniasEntity> getColoniasById(@Param("municipioId") Integer municipioId,
            @Param("coloniaId") Integer coloniaId);

    @Query(value = "select c from TipoCatalogoColoniasEntity c where c.codigoPostal = :codigoPostal")
    Optional<List<TipoCatalogoColoniasEntity>> getColoniasByCodigoPostal(@Param("codigoPostal") String codigoPostal);

    @Query(value = """
                SELECT
                    c.c_id AS id,
                    c.c_nombre AS nombre,
                    c.c_tipo_asentamiento AS tipoAsentamiento,
                    c.c_codigo_postal AS codigoPostal,
                    c.c_localidad AS localidad,
                    c.c_municipio AS municipio,
                    m.m_nombre AS nombreMunicipio,
                    e.id AS idEstado,
                    e.estado AS nombreEstado
                FROM tc_colonias c
                LEFT JOIN tc_municipios m ON c.c_municipio = m.m_id
                LEFT JOIN tc_estados e ON m.m_estado = e.id
                WHERE c.c_codigo_postal = :codigoPostal
            """, nativeQuery = true)
    List<ColoniaResponse> getColoniasResponseByCodigoPostal(@Param("codigoPostal") String codigoPostal);

}

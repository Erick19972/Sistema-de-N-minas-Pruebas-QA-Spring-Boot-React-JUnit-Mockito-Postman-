package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.api.sistema.configuracion.fup.interfaces.EmpleadoFupProjection;
import rh.core.persistence.model.FupEntity;

import java.util.List;

@Repository
public interface EmpleadoFupRepository extends JpaRepository<FupEntity, Long> {

    @Query(value = """
       SELECT
		   fi.rfc,
           fi.nombre AS nombre,
           fi.apellido_paterno as PrimerApellido,
		   fi.apellido_materno as SegundoApellido,
           e.id_numero_empleado AS numeroEmpleado,
           r.numero AS region,
           f.tipo_nomina AS tipoNomina,
           e.nss AS numeroSeguroSocial,
           tct.nivel_educativo AS centroDeTrabajo,
           e.curp AS curp,
           g.tipo AS sexo,
           fi.fecha AS antiguedad,
           nme.estudios AS nivelMaximoPreparacion
        FROM
            public.empleado e
        JOIN
            public.filiacion fi ON fi.id = e.filiacion_id
        LEFT JOIN
            public.tipo_centro_trabajo tct ON e.area = tct.id_tipo_centro
        LEFT JOIN
            public.genero g ON e.genero_id = g.id
        LEFT JOIN
            public.fup f ON e.id_numero_empleado = f.empleado_id
        LEFT JOIN
            public.nivel_maximo_de_estudios nme ON e.nivel_maximo_de_estudios_id = nme.codigo
        LEFT JOIN
            public.region r ON tct.region_id = r.id
        WHERE
            fi.rfc = :rfc
       """, nativeQuery = true)
    List<EmpleadoFupProjection> listarEmpleadosFupPorRFC(@Param("rfc") String rfc);

}

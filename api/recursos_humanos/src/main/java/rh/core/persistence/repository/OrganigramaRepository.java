package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rh.api.sistema.configuracion.organigrama.interfaces.OrganigramaProjection;
import rh.core.persistence.model.PuestoEntity;

public interface OrganigramaRepository extends JpaRepository<PuestoEntity, Integer> {

        @Query(value = " SELECT DISTINCT PJ.puesto_id AS puestoId, PJ.puesto_superior_id AS puestoSuperiorId, "
                        + " P.descripcion AS descripcion, FI.nombre AS nombre,  "
                        + " (CASE WHEN (SELECT COUNT(*) FROM puesto_jerarquia subPJ WHERE subPJ.puesto_superior_id = PJ.puesto_id) > 0 THEN true ELSE false END)  "
                        + " AS tienePersonasACargo  "
                        + " FROM public.tipo_centro_trabajo AS TC  "
                        + " INNER JOIN public.empleado_asignacion AS EA ON EA.tipo_centro_trabajo_id = TC.id_tipo_centro "
                        + " INNER JOIN public.puesto_jerarquia PJ ON (PJ.puesto_superior_id = :puestoSuperiorId OR (:puestoSuperiorId = 0 AND PJ.puesto_superior_id IS NULL)) "
                        + " INNER JOIN public.puesto AS P ON P.id = EA.puesto_id AND PJ.puesto_id = P.id "
                        + " LEFT JOIN public.empleado AS EM ON EM.id_numero_empleado = EA.empleado_id "
                        + " LEFT JOIN public.filiacion AS FI ON FI.id = EM.filiacion_id "
                        + " WHERE  "
                        + " (:oficinasCentralesId IS NULL OR TC.oficina_central_id = :oficinasCentralesId)  "
                        + " AND (:regionId IS NULL OR TC.region_id = :regionId) "
                        + " AND (:supervisionId IS NULL OR TC.supervision_id = :supervisionId) "
                        + " AND (:escuelaId IS NULL OR TC.escuela_id = :escuelaId)", nativeQuery = true)
        List<OrganigramaProjection> findOrganigrama(@Param("puestoSuperiorId") Integer puestoSuperiorId,
                        @Param("oficinasCentralesId") Integer oficinasCentralesId,
                        @Param("regionId") Integer regionId,
                        @Param("supervisionId") Integer supervisionId,
                        @Param("escuelaId") Integer escuelaId);
}

package rh.core.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.api.sistema.configuracion.fup.interfaces.ClaveFederalProjection;
import rh.api.sistema.configuracion.plazas.RequestPlazaEstatus;
import rh.api.sistema.configuracion.plazas.interfaces.TabeSpDatosPlazaProjection;
import rh.core.persistence.model.TabeSpEntity;

@Repository
public interface TabeSpRepository extends JpaRepository<TabeSpEntity, Integer> {

        @Query(value = "SELECT DISTINCT cvefed, "
                        + " cat "
                        + "FROM public.tabe_sp "
                        + "WHERE puesto = :puesto ", nativeQuery = true)
        List<ClaveFederalProjection> listaClavesFederales(@Param("puesto") String puesto);

        @Query(value = "SELECT id, "
                        + " cvefed, "
                        + " puesto, "
                        + " cat, "
                        + " sueldo, "
                        + " hrs, "
                        + " plaza_presupuestal "
                        + "FROM public.tabe_sp "
                        + "WHERE cvefed = :cvefed ", nativeQuery = true)
        List<ClaveFederalProjection> getDataByCveFed(@Param("cvefed") String cvefed);

        @Modifying(clearAutomatically = true)
        @Query(value = "UPDATE public.tabe_sp t"
                        + " SET empleado_id = :empleado_id "
                        + " WHERE t.cvefed = :cvefed "
                        + " AND t.puesto = :puesto "
                        + " AND t.cat = :cat ", nativeQuery = true)
        Integer actualizarEmpleadoPlaza(@Param("cvefed") String cvefed,
                        @Param("puesto") String puesto,
                        @Param("cat") String cat,
                        @Param("empleado_id") Integer empleado_id);

        @Query(value = "SELECT "
                        + " t.id AS id, "
                        + " t.cvefed AS cvefed, "
                        + " t.cat AS cat, "
                        + " t.sueldo AS sueldo, "
                        + " t.hrs AS hrs, "
                        + " t.empleado_id AS empleadoId, "
                        + " t.estatus AS estatus "
                        + " FROM "
                        + " public.tabe_sp t "
                        + " WHERE t.estatus IS NULL ", nativeQuery = true)
        List<TabeSpDatosPlazaProjection> plazasPorAprobar();

        @Modifying(clearAutomatically = true)
        @Query(value = "UPDATE public.tabe_sp "
                        + " SET estatus = :#{#request.estatus} "
                        + " WHERE tabe_sp.id = :#{#request.id} ", nativeQuery = true)
        Integer acturalizarEstatusPlaza(RequestPlazaEstatus request);

        @Query(value = "SELECT DISTINCT plaza_presupuestal "
                        + " FROM tabe_sp WHERE plaza_presupuestal IS NOT NULL", nativeQuery = true)
        List<String> findDistinctPlazaPresupuestal();

}

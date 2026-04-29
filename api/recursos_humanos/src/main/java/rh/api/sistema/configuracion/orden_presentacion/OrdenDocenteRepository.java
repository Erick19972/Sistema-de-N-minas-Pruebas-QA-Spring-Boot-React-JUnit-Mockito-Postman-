package rh.api.sistema.configuracion.orden_presentacion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrdenDocenteRepository extends JpaRepository<OrdenDocente, Long> {
    @Query("SELECT o FROM OrdenDocente o WHERE o.rfc = :rfc AND o.idTramiteEmpleado = :idTramiteEmpleado")
    List<OrdenDocente> findByRfc(@Param("rfc") String rfc, @Param("idTramiteEmpleado") Integer idTramiteEmpleado);

    Optional<OrdenDocente> findTopByRfcAndIdTramiteEmpleadoOrderByIdOrdenDocenteDesc(String rfc, Integer idTramiteEmpleado);

    Optional<OrdenDocente> findByRfcAndIdTramiteEmpleado(String rfc, Integer idTramiteEmpleado);

    boolean existsByRfc(String rfc);

    boolean existsByRfcAndIdTramiteEmpleado(String rfc, int tramiteId);

}

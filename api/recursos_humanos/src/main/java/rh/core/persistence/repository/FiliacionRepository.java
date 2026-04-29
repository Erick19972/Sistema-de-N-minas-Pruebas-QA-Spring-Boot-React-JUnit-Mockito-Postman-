package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rh.api.sistema.configuracion.fup.interfaces.FupDatosNombreDTO;
import rh.api.sistema.configuracion.fup.interfaces.FupDatosRfcDTO;
import rh.core.persistence.model.FiliacionEntity;

public interface
FiliacionRepository extends JpaRepository<FiliacionEntity, Integer> {
    @Modifying
    @Query("UPDATE FupEntity f SET f.nombre = :#{#datos.nombre}, " +
            "f.primerApellido = :#{#datos.primerApellido}, " +
            "f.segundoApellido = :#{#datos.segundoApellido} " +
            "WHERE f.empleadoId = :#{#datos.empleadoId}")
    int actualizarNombreByEmpleadoId(@Param("datos") FupDatosNombreDTO datos);

    @Modifying
    @Query("UPDATE FupEntity f SET f.rfc = :#{#datos.rfc} " +
            "WHERE f.empleadoId = :#{#datos.empleadoId}")
    int actualizarRfcByEmpleadoId(@Param("datos") FupDatosRfcDTO datos);
}

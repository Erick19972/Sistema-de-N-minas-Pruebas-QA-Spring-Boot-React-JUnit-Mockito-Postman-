package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.PermisosSistema;
import rh.core.persistence.model.RolPermiso;
import rh.core.persistence.model.RolPermisoId;

import java.util.List;

@Repository
public interface PermisosRepository extends JpaRepository<PermisosSistema, Long> {

    List<PermisosSistema> findByHabilitado(Boolean habilitado);

    @Query("select rp from RolPermiso rp where rp.id.rolSistema = :rolId")
    List<RolPermiso> findAllPermisosByRole(@Param("rolId") Long rolId);

    @Query("select rp from RolPermiso rp " +
            "where rp.id.rolSistema = :rolId " +
            "  and rp.permisosSistema.pantalla.id = :pantallaId")
    List<RolPermiso> findAllPermisosByRoleAndPantalla(
            @Param("rolId") Long rolId,
            @Param("pantallaId") Long pantallaId
    );

}

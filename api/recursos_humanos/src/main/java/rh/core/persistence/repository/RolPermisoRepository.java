package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.RolPermiso;
import rh.core.persistence.model.RolPermisoId;

@Repository
public interface RolPermisoRepository extends JpaRepository<RolPermiso, RolPermisoId> {

    @Modifying
    @Transactional
    @Query("delete from RolPermiso rp where rp.id.rolSistema = :rolId")
    void deleteByRolId(@Param("rolId") Long rolId);
}

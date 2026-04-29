package rh.core.persistence.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.RolSistema;

@Repository
public interface RolSistemaRepository extends JpaRepository<RolSistema,Long> {

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value="delete from rol_access r where r.role_id = :role_id")
    int deleteAccessFromRolSistema( @Param("role_id") Long role_id );

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value="insert into rol_access (role_id,menu_item_id) values(:role_id,:menuItemId)")
    int insertAccessFromRolSistema( @Param("role_id") Long role_id, @Param("menuItemId") Integer menuItemId );

}

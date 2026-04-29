package rh.core.persistence.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.MenuItem;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem,Integer> {

    @Transactional
    @Modifying
    @Query("update MenuItem m set m.habilitado = :habilitado, m.tipoItem = :tipoItem, m.bgImagen = :bgImagen, m.link = :link, m.icono = :icono, m.secuencia = :secuencia, " +
            "m.title = :title, m.parentId = :parentId where m.id = :id ")
    int updateMenuItem(@Param("id") Integer id, @Param("habilitado") Boolean habilitado, @Param("tipoItem") String tipoItem, @Param("bgImagen") String bgImagen,
                            @Param("link") String link,@Param("icono") String icono, @Param("secuencia") Integer secuencia, @Param("title") String title,
                       @Param("parentId") Integer parentId);

}

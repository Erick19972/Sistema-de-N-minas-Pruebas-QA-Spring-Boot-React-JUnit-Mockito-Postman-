package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.api.sistema.configuracion.fup.interfaces.ClaveFederalProjection;
import rh.core.persistence.model.TabiSpEntity;

import java.util.List;

@Repository
public interface TabiSpRepository extends JpaRepository<TabiSpEntity, Integer> {

    @Query(value = "SELECT cvefed "
            + "FROM public.tabi_sp "
            + "WHERE cate = :cate ", nativeQuery = true)
    List<ClaveFederalProjection> listaClavesFederales(@Param("cate") String cate);
}

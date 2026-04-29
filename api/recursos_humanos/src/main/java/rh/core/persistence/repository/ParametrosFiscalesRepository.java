package rh.core.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.ParametrosFiscalesEntity;
import java.util.List;


@Repository
public interface ParametrosFiscalesRepository extends JpaRepository<ParametrosFiscalesEntity, Integer> {

    Optional<ParametrosFiscalesEntity> findByNombre(String nombre_parametro);

    //List<ParametrosFiscalesEntity> findByNombre_parametroList(String nombre_parametro);
}
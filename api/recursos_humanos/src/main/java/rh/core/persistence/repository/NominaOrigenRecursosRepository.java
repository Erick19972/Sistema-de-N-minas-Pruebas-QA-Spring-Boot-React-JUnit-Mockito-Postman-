package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaOrigenRecursoEntity;

import java.util.List;

public interface NominaOrigenRecursosRepository extends JpaRepository<NominaOrigenRecursoEntity, Integer> {

    List<NominaOrigenRecursoEntity> findAll();

    List<NominaOrigenRecursoEntity> findByOrigenRecurso(String cOrigenRecurso);

}

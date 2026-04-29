package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.NominaMotorCatModeloEntity;


@Repository
public interface NominaMotorCatModeloRepository extends JpaRepository< NominaMotorCatModeloEntity,Long> {
 
    
    public NominaMotorCatModeloEntity findByNombre(String nombre);

    public NominaMotorCatModeloEntity getById(Integer id);
    
}

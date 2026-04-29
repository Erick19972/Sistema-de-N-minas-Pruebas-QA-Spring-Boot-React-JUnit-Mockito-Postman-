package rh.core.persistence.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.MotorNominaClaveFederalCatEntity;

import java.util.Optional;

@Repository
public interface MotorNominaClaveFederalRepository extends JpaRepository<MotorNominaClaveFederalCatEntity,Long> {


    Optional<MotorNominaClaveFederalCatEntity> findById( Long id);

    Optional<MotorNominaClaveFederalCatEntity> findByCvefed( String cveFedVal);

     Optional<MotorNominaClaveFederalCatEntity> findClaveFederalCatByCvefed( String cveFedVal);

    Optional<MotorNominaClaveFederalCatEntity> findByCvefedIgnoreCase(String cvefed);


}

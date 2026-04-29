package rh.core.persistence.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.VacantesEntity;

import java.util.List;

@Repository
public interface VacantesRepository  extends JpaRepository<VacantesEntity, Integer> {

    // Consulta personalizada para obtener solo vacantes abiertas
    List<VacantesEntity> findByEstatus(String estatus);

    /**
     * Actualiza una vacante por clave federal, asignando el RFC, estado del trámite y tipo de personal.
     */
    @Transactional
    @Modifying
    @Query("UPDATE VacantesEntity v SET v.rfc = :rfc, v.estadoTramite = 1, v.estatus = 'En proceso', v.tipoPersonal = :tipoPersonal WHERE v.claveFederal = :claveFederal")
    int updateVacanteByClaveFederal(String claveFederal, String rfc, String tipoPersonal);


    // Consulta por RFC
    List<VacantesEntity> findByRfc(String rfc);

    // Consulta para vacantes con estado_tramite no nulo y estatus "En proceso"
    List<VacantesEntity> findByEstadoTramiteIsNotNullAndEstatus(String estatus);


}

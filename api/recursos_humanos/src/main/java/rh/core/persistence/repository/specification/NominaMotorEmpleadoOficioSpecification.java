package rh.core.persistence.repository.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.MotorNominaPercepcionEntity;
import rh.core.persistence.model.NominaMotorEmpleadoOficio;
import rh.core.persistence.model.PersonaEntity;

import java.util.ArrayList;
import java.util.List;

public class NominaMotorEmpleadoOficioSpecification {

    public static Specification<NominaMotorEmpleadoOficio> withFilters(
            String rfc,
            String nombreCompleto,
            Integer desde,
            Integer hasta,
            String cveEstatal,
            String descripcion,
            String numeroEmpleado) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            Join<NominaMotorEmpleadoOficio, EmpleadoEntity> empleadoJoin = root.join("empleadoId");
            Join<EmpleadoEntity, PersonaEntity> personaJoin = empleadoJoin.join("persona");
            Join<NominaMotorEmpleadoOficio, MotorNominaPercepcionEntity> percepcionJoin = root.join("percepcion_id");

            if (rfc != null && !rfc.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(personaJoin.get("rfc")), "%" + rfc.toUpperCase() + "%"));
            }

            if (nombreCompleto != null && !nombreCompleto.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(
                                criteriaBuilder.concat(
                                        criteriaBuilder.concat(personaJoin.get("nombre"), " "),
                                        personaJoin.get("primerApellido"))),
                        "%" + nombreCompleto.toUpperCase() + "%"));
            }

            if (desde != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("desde"), desde));
            }

            if (hasta != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("hasta"), hasta));
            }

            if (cveEstatal != null && !cveEstatal.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(percepcionJoin.get("codigoEstatal")),
                        "%" + cveEstatal.toUpperCase() + "%"));
            }

            if (numeroEmpleado != null && !numeroEmpleado.trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(
                        empleadoJoin.get("numeroEmpleado"), numeroEmpleado));
            }

            if (descripcion != null && !descripcion.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.upper(percepcionJoin.get("descripcion")),
                        "%" + descripcion.toUpperCase() + "%"));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
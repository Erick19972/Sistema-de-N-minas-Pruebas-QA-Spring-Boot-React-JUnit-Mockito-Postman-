package rh.core.persistence.repository.specification;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import jakarta.persistence.criteria.Predicate;
import rh.core.persistence.model.MotorNominaPercepcionEntity;

import java.util.ArrayList;
import java.util.List;

@Component
public class MotorNominaPercepcionSpecification {

    public static Specification<MotorNominaPercepcionEntity> withFilters(
            String cveFederal, String cveEstatal, String descripcion, String tipoConcepto, String tipo) {
        
        return (root, query, criteriaBuilder) -> {
            
            List<Predicate> predicates = new ArrayList<>();

            if (cveFederal != null && !cveFederal.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.upper(root.get("codigoFederal")), "%" + cveFederal.toUpperCase() + "%"));
            }

            if (cveEstatal != null && !cveEstatal.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.upper(root.get("codigoEstatal")), "%" + cveEstatal.toUpperCase() + "%"));
            }

            if (descripcion != null && !descripcion.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.upper(root.get("descripcion")), "%" + descripcion.toUpperCase() + "%"));
            }

            if (tipo != null && !tipo.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.upper(root.get("tipo")), "%" + tipo.toUpperCase() + "%"));
            }

            if (tipoConcepto != null && !tipoConcepto.trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.upper(root.get("tipoConcepto")), "%" + tipoConcepto.toUpperCase() + "%"));
            }
            
            query.orderBy(criteriaBuilder.asc(root.get("id")));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
package rh.api.sistema.configuracion.nomina_motor_tabuladores.specification;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import rh.core.persistence.model.NominaMotorTabuladoresEntity;

import java.util.ArrayList;
import java.util.List;

public class NominaMotorTabuladoresSpecification {

    public static Specification<NominaMotorTabuladoresEntity> findByCriteria(
            Integer tabuladorNombreId, Long cveFedId, Long puestoId, Long categoriaId, Integer tipoTabulador) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (tabuladorNombreId != null) {
                predicates.add(criteriaBuilder.equal(root.get("tabuladorNombre").get("id"), tabuladorNombreId));
            }

            // --- LÓGICA DE FILTRADO CORREGIDA ---
            if (cveFedId != null) {
                predicates.add(criteriaBuilder.equal(root.get("cveFed").get("id"), cveFedId));
            }
            if (puestoId != null) {
                predicates.add(criteriaBuilder.equal(root.get("puesto").get("id"), puestoId));
            }
            if (categoriaId != null) {
                predicates.add(criteriaBuilder.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (tipoTabulador != null) {
                predicates.add(criteriaBuilder.equal(root.get("pk").get("tipoTabuladorId"), tipoTabulador));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
package rh.api.sistema.configuracion.orden_presentacion;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.DocsFiliacionEntity;

public interface TeDocsRepository extends JpaRepository<DocsFiliacionEntity, String> {
}

package rh.api.sistema.configuracion.organigrama;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.organigrama.interfaces.OrganigramaDTO;
import rh.api.sistema.configuracion.organigrama.interfaces.OrganigramaProjection;
import rh.api.sistema.configuracion.organigrama.interfaces.OrganigramaRequest;
import rh.core.persistence.repository.OrganigramaRepository;

@Service
@Slf4j
public class OrganigramaService {
    @Autowired
    private OrganigramaRepository organigramaRepository;

    public List<OrganigramaDTO> obtenerOrganigrama(OrganigramaRequest request) {

        // Obtener proyecciones con superior
        List<OrganigramaProjection> projections = organigramaRepository
                .findOrganigrama(request.getPuestoSuperiorId(), request.getOficinasCentralesId(),
                        request.getRegionId(),
                        request.getSupervisionId(), request.getEscuelaId());
        // Transformar las proyecciones en DTOs
        return projections.stream().map(projection -> {
            OrganigramaDTO dto = new OrganigramaDTO();
            dto.setPuestoId(projection.getPuestoId());
            dto.setPuestoSuperiorId(projection.getPuestoSuperiorId());
            dto.setDescripcion(projection.getDescripcion());
            dto.setNombre(projection.getNombre());
            dto.setTienePersonasACargo(projection.getTienePersonasACargo());
            return dto;
        }).collect(Collectors.toList());

    }

}

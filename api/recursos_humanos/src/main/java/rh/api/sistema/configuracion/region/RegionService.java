package rh.api.sistema.configuracion.region;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.core.exception.ApiException;
import rh.core.persistence.model.RegionEntity;
import rh.core.persistence.repository.RegionRepository;

@Service
@Slf4j
public class RegionService {

    @Autowired
    private RegionRepository regionRepository;

    public ResponseEntity<?> obtenerRegionPorId(final Integer idRegion) {
        if (idRegion == null)
            throw new IllegalArgumentException("El id de la region no puede ser null");

        try {
            Optional<RegionEntity> resultR = regionRepository.findById(idRegion);

            RegionEntity region = resultR
                    .orElseThrow(() -> new ApiException("No se encontraron datos par el ID: " + idRegion));

            return ResponseEntity.ok(region);
        } catch (Exception e) {
            log.error("Ocurrio un error inesperado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado.");
        }
    }

    public List<RegionEntity> obtenerRegiones() throws Exception {
        try {
            return regionRepository.findAll();
        } catch (DataAccessException e) {
            log.error("Error al obtener las Regiones: {}", e.getMessage(), e);
            throw new DataRetrievalFailureException("Ocurrio un error al obtener la lista de Regiones.", e);
        } catch (Exception e) {
            log.error("Error inesperado en el metodo obtenerRegiones: {}", e.getMessage(), e);
            throw new Exception("Ocurrio un error inesperado al obtener la lista de Regiones");
        }
    }

    public ResponseEntity<?> obtenerRegionPorOficinaId(final Integer id) {
        if (id == null)
            throw new IllegalArgumentException("El id de la region no puede ser null");

        try {
            List<RegionEntity> regiones = regionRepository.findByOficinasCentralesId(id);
            if (regiones.isEmpty()) {
                throw new ApiException(
                        "No se encontraron regiones para el oficinasCentralesId: " + id);
            }

            return ResponseEntity.ok(regiones);
        } catch (Exception e) {
            log.error("Ocurrio un error inesperado: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ocurrio un error inesperado.");
        }
    }
}

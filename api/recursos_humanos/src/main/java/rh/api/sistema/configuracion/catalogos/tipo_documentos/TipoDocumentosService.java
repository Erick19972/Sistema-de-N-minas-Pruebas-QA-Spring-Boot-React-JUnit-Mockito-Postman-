package rh.api.sistema.configuracion.catalogos.tipo_documentos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.core.persistence.model.TipoDocumentoEntity;
import rh.core.persistence.repository.TipoDocumentoRepository;

import java.util.List;
import java.util.Map;

@Service
public class TipoDocumentosService {

    @Autowired
    private TipoDocumentoRepository repository;

    public List<TipoDocumentoEntity> obtenerTipoDocumentos(Integer tipoCargaId, Integer tipoTramiteId) {
        return repository.findByFiltros(tipoCargaId, tipoTramiteId);
    }

    public List<TipoDocumentoEntity> obtenerTipoDocumentosFirmaElectronica(){
        return repository.findFirmaElectronica();
    }

    public TipoDocumentoEntity obtenerTipoDocumentoPorID( Integer tipoDocumentoId ){
        return repository.findById(tipoDocumentoId).orElseThrow(() -> new IllegalArgumentException("No se encontrò el tipo de documento"));
    }

    @Transactional
    public ResponseEntity<?> crearTipoDocumento(TipoDocumentoEntity tipoDocumento) {
        repository.save(tipoDocumento);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Tipo de documento creado correctamente."));
    }

    @Transactional
    public ResponseEntity<?> crearTipoDocumento(List<TipoDocumentoEntity> lstTipoDocumentos) {

        for( TipoDocumentoEntity tipoDocumento: lstTipoDocumentos ){
            try {
                repository.save(tipoDocumento);
            }catch(Exception e){
                e.printStackTrace();
            }
        }


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Tipo de documento creado correctamente."));
    }

    @Transactional
    public ResponseEntity<?> actualizarTipoDocumento(Integer id, TipoDocumentoEntity tipoDocumento) {
        TipoDocumentoEntity existente = obtenerTipoDocumentoPorID(id);
        existente.setNombreDocumento(tipoDocumento.getNombreDocumento());
        existente.setDescripcion(tipoDocumento.getDescripcion());
        existente.setTipoTramiteId(tipoDocumento.getTipoTramiteId());
        existente.setTipoAutorizacionId(tipoDocumento.getTipoAutorizacionId());
        existente.setHabilitado(tipoDocumento.getHabilitado());
        existente.setTipoCargaId(tipoDocumento.getTipoCargaId());
        existente.setNumFirmasRequeridas(tipoDocumento.getNumFirmasRequeridas());
        repository.save(existente);
        return ResponseEntity
                .ok(Map.of("mensaje", "Tipo de documento actualizado correctamente."));
    }

    @Transactional
    public ResponseEntity<?> obtenerTipoDocumento(Integer id) {
        TipoDocumentoEntity t = getTipoDocumentoEntity(id);
        return  ResponseEntity
                .ok(Map.of(
                        "mensaje", "Tipo de documento encontrado.",
                        "tipoDocumento", t
                ));
    }

    @Transactional
    public void eliminarTipoDocumento( Integer id ){
        repository.deleteById(id);

    }

    private TipoDocumentoEntity getTipoDocumentoEntity(Integer id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("No se encontró el tipo de documento con ID " + id)
                );
    }
}

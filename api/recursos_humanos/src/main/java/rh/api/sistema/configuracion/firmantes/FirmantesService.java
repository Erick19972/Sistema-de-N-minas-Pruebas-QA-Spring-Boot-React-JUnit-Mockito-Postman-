package rh.api.sistema.configuracion.firmantes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.constantes.TipoDocumento;
import rh.api.sistema.configuracion.documentos.DocumentosService;

import java.util.List;
import java.util.Map;

@Service
public class FirmantesService  {

    @Autowired
    DocumentosService documentosService;

    public Boolean asignarFirmantes( Integer documentoEmpleadoId, TipoDocumento tipoDocumento ) {

        ResponseEntity<?> firmRes = documentosService.listarFirmantes(tipoDocumento.getId(), true);
        if (firmRes.getStatusCode() == HttpStatus.OK) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> lista = (List<Map<String, Object>>) ((Map<?, ?>) firmRes.getBody())
                    .get("firmantes");
            List<Integer> ids = lista.stream()
                    .map(m -> (Integer) m.get("id"))
                    .toList();
            documentosService.asignarFirmantes(documentoEmpleadoId, ids);
        }

        return true;

    }

}

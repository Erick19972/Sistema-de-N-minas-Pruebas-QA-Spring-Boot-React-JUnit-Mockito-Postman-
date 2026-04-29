package rh.api.sistema.configuracion.catalogos.tipos_justificante;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rh.core.persistence.model.CatTipoJustificanteEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/catalogos/tipos-justificantes")
@Slf4j
public class TipoJustificantesController {

    @Autowired
    TipoJustificanteService service;

    @GetMapping
    public ResponseEntity<List<CatTipoJustificanteEntity>> getAllCatTipoJustificanteEntity(){
        return ResponseEntity.ok().body( service.getAllCatTipoJustificante());
    }

}

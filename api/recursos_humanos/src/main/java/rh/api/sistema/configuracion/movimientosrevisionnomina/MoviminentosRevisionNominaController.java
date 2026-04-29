package rh.api.sistema.configuracion.movimientosrevisionnomina;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.MovimientosRevisionNominaEntity;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/movimientos-revision")
@RequiredArgsConstructor
@Slf4j
public class MoviminentosRevisionNominaController {

    @Autowired
    MovimientosRevisionNominaService service;

    @GetMapping("/{periodo}")
    public ResponseEntity<List<MovimientosRevisionNominaEntity>> getMoviminetosPorPeriodo(@PathVariable Integer periodo){
        return ResponseEntity.ok().body(service.getMovimientosRevisionPorPeriodo(periodo));
    }

}

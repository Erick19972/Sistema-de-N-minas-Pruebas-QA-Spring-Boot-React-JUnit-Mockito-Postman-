package rh.api.sistema.configuracion.periodo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.core.persistence.model.PeriodosEntity;
import rh.core.persistence.repository.PeriodoRepository;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/periodos")
public class PeriodoController {

    @Autowired
    private PeriodoService periodoService;

    @Autowired
    private PeriodoRepository periodoRepository;

    @GetMapping("/actual")
    public ResponseEntity<?> getPeriodoActual() {
        Optional<PeriodosEntity> actual = periodoService.consultarUltimoInsertado();
        return actual.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "No hay periodos registrados.")));
    }

    @PostMapping
    public ResponseEntity<?> postAvanzarPeriodo(
            @RequestHeader(value = "X-Usuario", required = false) String usuario) {
        try {
            PeriodosEntity nuevo = periodoService.avanzarPeriodo(usuario != null ? usuario : "sistema");
            return ResponseEntity.ok(Map.of(
                    "message", "Periodo generado correctamente.",
                    "periodo", nuevo.getPeriodo(),
                    "fechaInicio", nuevo.getFechaInicio(),
                    "fechaFin", nuevo.getFechaFin(),
                    "isActual", nuevo.getIsActual()
            ));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/todos")
    public ResponseEntity<?> listarTodos(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size,
                                         @RequestParam(defaultValue = "id,desc") String sort) {
        Pageable pageable = toPageable(page, size, sort);
        Page<PeriodosEntity> pagina = periodoRepository.findAll(pageable);
        return ResponseEntity.ok(pagina);
    }

    @GetMapping("/por-fechas")
    public ResponseEntity<?> buscarPorFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fechaInicio,asc") String sort) {

        if (hasta.isBefore(desde)) {
            return ResponseEntity.badRequest().body(Map.of("error", "'hasta' no puede ser anterior a 'desde'."));
        }
        Pageable pageable = toPageable(page, size, sort);
        return ResponseEntity.ok(periodoRepository.buscarPorTraslapeFechas(desde, hasta, pageable));
    }

    @GetMapping("/por-periodos")
    public ResponseEntity<?> buscarPorRangoDePeriodos(@RequestParam String desde,
                                                      @RequestParam String hasta,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size,
                                                      @RequestParam(defaultValue = "periodo,asc") String sort) {
        if (!desde.matches("\\d{6}") || !hasta.matches("\\d{6}")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Use formato YYYYPP. Ejemplo: 202501."));
        }
        if (desde.compareTo(hasta) > 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "'desde' no puede ser mayor que 'hasta'."));
        }
        Pageable pageable = toPageable(page, size, sort);
        return ResponseEntity.ok(periodoRepository.findByPeriodoBetween(desde, hasta, pageable));
    }

    private Pageable toPageable(int page, int size, String sort) {
        String[] s = sort.split(",", 2);
        String campo = s[0].trim();
        Sort.Direction dir = (s.length > 1 && "desc".equalsIgnoreCase(s[1].trim()))
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(new Sort.Order(dir, campo)));
    }
}

package rh.api.sistema.configuracion.reloj_checador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.sistema.configuracion.reloj_checador.dto.AttendanceBaseInfoDTO;
import rh.api.sistema.configuracion.reloj_checador.dto.EmpleadoAttendanceDTO;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/reloj-checador")
public class RelojChecadorController {

    @Autowired
    private RelojChecadorService service;

    @PostMapping("/sincronizar")
    public ResponseEntity<?> sincronizar(@RequestBody Map<String, String> body) {
        String personId = body.get("personId");
        Map<String, Object> resp = service.sincronizarConHikVision(personId);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/attendance/report")
    public ResponseEntity<String> attendanceReport(@RequestBody String jsonBody) {
        String resp = service.attendanceReport(jsonBody);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/dias-habiles")
    public ResponseEntity<?> obtenerDiasHabiles(
            @RequestParam String desde,
            @RequestParam String hasta) throws Exception {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date fechaInicio = sdf.parse(desde);
        Date fechaFin = sdf.parse(hasta);

        Map<String, Object> resultado = service.obtenerDiasHabiles(fechaInicio, fechaFin);
        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/attendance/procesar")
    public ResponseEntity<Map<String, Object>> procesarAttendance(
            @RequestParam Long idUsuario,
            @RequestBody String jsonBody) {
        Map<String, Object> res = service.procesarAsistenciasDesdeAttendance(idUsuario, jsonBody);
        return ResponseEntity.ok(res);
    }


    @PostMapping("/attendance/report/agrupado-con-empleado")
    public ResponseEntity<Hashtable<Integer, EmpleadoAttendanceDTO>> attendanceAgrupadoConEmpleado(@RequestBody String jsonBody) {
        Hashtable<Integer, EmpleadoAttendanceDTO> res = service.attendanceAgrupadoConEmpleado(jsonBody);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/sincronizacion")
    public ResponseEntity<Map<String, Object>> getInfoSincronizacion(
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta,
            @RequestParam(required = false) Integer page,   // default 0
            @RequestParam(required = false) Integer size    // default 10
    ) {
        Map<String, Object> res = service.getInfoSincronizacion(desde, hasta, page, size);
        return ResponseEntity.ok(res);
    }

}

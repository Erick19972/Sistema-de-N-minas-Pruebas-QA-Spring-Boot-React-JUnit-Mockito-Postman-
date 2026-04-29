package rh.api.sistema.configuracion.reloj_checador;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import rh.api.sistema.configuracion.reloj_checador.config.HikApiProperties;
import rh.api.sistema.configuracion.reloj_checador.dto.AttendanceBaseInfoDTO;
import rh.api.sistema.configuracion.reloj_checador.dto.AttendanceMovimientoDTO;
import rh.api.sistema.configuracion.reloj_checador.dto.EmpleadoAttendanceDTO;
import rh.api.sistema.configuracion.reloj_checador.dto.PersonInfoDTO;
import rh.api.sistema.configuracion.utils.HmacUtil;
import rh.core.persistence.model.*;
import rh.core.persistence.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;

import java.time.*;
import java.util.Hashtable;


import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;

@Service
public class RelojChecadorService {

    @Autowired
    private RestTemplate hikRestTemplate;

    @Autowired
    private HikApiProperties props;

    @Autowired
    private DiasFestivosRepository diasFestivosRepository;

    // Repositorios para DB
    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private RegistroAsistenciaRepository registroAsistenciaRepository;

    @Autowired
    private InfoSincroniacionRelojChecadorRepository infoSyncRepo;

    @Autowired
    private UsuariosRegistradosRepository usuarioRegistradoRepository;


    private final boolean MOCK_USERINFO = false;


    private String buildStringToSign(String method, String path) {
        return method + "\n" +
                props.getAccept() + "\n" +
                props.getContentType() + "\n" +
                "x-ca-key:" + props.getAppKey() + "\n" +
                path;
    }

    private HttpHeaders buildSignedHeaders(String signature) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", props.getAccept());
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-ca-key", props.getAppKey());
        headers.set("x-ca-signature", signature);
        headers.set("x-ca-signature-headers", props.getSignatureHeaders()); // normalmente: x-ca-key
        return headers;
    }

    public Map<String, Object> sincronizarConHikVision(String personId) {
        final String method = "POST";
        final String path = props.getPersonInfoPath();
        String stringToSign = buildStringToSign(method, path);
        String signature    = HmacUtil.generateSignature(stringToSign, props.getAppSecret());

        HttpHeaders headers = buildSignedHeaders(signature);

        Map<String, Object> body = new HashMap<>();
        body.put("personId", personId);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        String url = props.getBaseUrl() + path;

        ResponseEntity<Map> response = hikRestTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
        return response.getBody();
    }

    public String attendanceReport(String jsonBody) {
        try {
            // Si el body es solicitud (attendanceReportRequest...), forzamos paginación 1/5000
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonBody);
            boolean esSolicitud = root.has("attendanceReportRequest");

            String bodyFinal = jsonBody;

            if (esSolicitud) {
                JsonNode req = root.path("attendanceReportRequest");
                // Clonar a objeto mutable
                ObjectNode reqObj = (ObjectNode) req.deepCopy();
                reqObj.put("pageNo", 1);
                reqObj.put("pageSize", 100);

                ObjectNode rootOut = mapper.createObjectNode();
                rootOut.set("attendanceReportRequest", reqObj);
                bodyFinal = mapper.writeValueAsString(rootOut);
            }

            final String method = "POST";
            final String path = props.getAttendancePath();

            String stringToSign = buildStringToSign(method, path);
            String signature    = HmacUtil.generateSignature(stringToSign, props.getAppSecret());

            HttpHeaders headers = buildSignedHeaders(signature);
            HttpEntity<String> entity = new HttpEntity<>(bodyFinal, headers);
            String url = props.getBaseUrl() + path;

            ResponseEntity<String> response = hikRestTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            return response.getBody();

        } catch (Exception ex) {
            registrarErrorAdhoc(
                    null,
                    "attendanceReport",
                    ex.getMessage(),
                    ex,
                    jsonBody != null ? jsonBody.substring(0, Math.min(2000, jsonBody.length())) : null
            );

            throw new RuntimeException("attendanceReport falló: " + ex.getMessage(), ex);
        }
    }


    /**
     * =============================================
     * NUEVA FUNCIÓN: Calcular días hábiles en un rango
     * =============================================
     *
     * @param desde Fecha inicial (inclusive)
     * @param hasta Fecha final (inclusive)
     * @return Mapa con total de días hábiles, lista de días hábiles y días festivos encontrados
     */
    public Map<String, Object> obtenerDiasHabiles(Date desde, Date hasta) {
        // Convertir a LocalDate para manejar los días fácilmente
        LocalDate fechaInicio = desde.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate fechaFin = hasta.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        // Buscar días festivos registrados en ese rango
        List<DiasFestivosEntity> diasFestivos = diasFestivosRepository.findByFechaBetween(desde, hasta);

        // Crear un set con las fechas festivas para comparación rápida
        Set<LocalDate> fechasFestivas = new HashSet<>();
        for (DiasFestivosEntity df : diasFestivos) {
            LocalDate inicioFestivo = df.getFecha().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate finFestivo = df.getFechaFin() != null
                    ? df.getFechaFin().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                    : inicioFestivo;

            // Agregar todos los días entre fecha y fecha_fin
            LocalDate tmp = inicioFestivo;
            while (!tmp.isAfter(finFestivo)) {
                fechasFestivas.add(tmp);
                tmp = tmp.plusDays(1);
            }
        }

        // Lista de días hábiles válidos
        List<LocalDate> diasHabiles = new ArrayList<>();

        LocalDate fechaActual = fechaInicio;
        while (!fechaActual.isAfter(fechaFin)) {
            DayOfWeek diaSemana = fechaActual.getDayOfWeek();

            boolean esFinDeSemana = (diaSemana == DayOfWeek.SATURDAY || diaSemana == DayOfWeek.SUNDAY);
            boolean esFestivo = fechasFestivas.contains(fechaActual);

            if (!esFinDeSemana && !esFestivo) {
                diasHabiles.add(fechaActual);
            }

            fechaActual = fechaActual.plusDays(1);
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("fechaInicio", fechaInicio);
        resultado.put("fechaFin", fechaFin);
        resultado.put("totalDiasHabiles", diasHabiles.size());
        resultado.put("diasHabiles", diasHabiles);
        resultado.put("diasFestivos", fechasFestivas);

        return resultado;
    }

//    /**
//     * Consulta el servicio de Attendance y agrupa por empleado,
//     * incluyendo la info del empleado en la estructura.
//     *
//     * Estructura: Hashtable<Integer, EmpleadoAttendanceDTO>
//     */
//    public Hashtable<Integer, EmpleadoAttendanceDTO> attendanceAgrupadoConEmpleado(String jsonBody) {
//        // 1) Reutilizamos la llamada existente
//        String raw = attendanceReport(jsonBody);
//
//        ObjectMapper mapper = new ObjectMapper();
//        Hashtable<Integer, EmpleadoAttendanceDTO> tabla = new Hashtable<>();
//
//        try {
//            JsonNode root = mapper.readTree(raw);
//            JsonNode data = root.path("data");
//            JsonNode records = data.path("record");
//
//            if (!records.isArray()) {
//                return tabla; // vacío
//            }
//
//            for (JsonNode rec : records) {
//                // --- personInfo ---
//                JsonNode personInfoNode = rec.path("personInfo");
//                if (personInfoNode.isMissingNode() || personInfoNode.isNull()) continue;
//
//                String personIdStr = personInfoNode.path("personID").asText(null);
//                if (personIdStr == null || personIdStr.isEmpty()) continue;
//
//                Integer personIdInt;
//                try {
//                    personIdInt = Integer.valueOf(personIdStr);
//                } catch (NumberFormatException nfe) {
//                    // si llega alfanumérico y quieres soportarlo, cambiamos a Hashtable<String, ...>
//                    continue;
//                }
//
//                // Mapeamos la info del empleado
//                PersonInfoDTO personInfo = mapper.convertValue(personInfoNode, PersonInfoDTO.class);
//
//                // --- attendanceBaseInfo ---
//                JsonNode base = rec.path("attendanceBaseInfo");
//                if (base.isMissingNode() || base.isNull()) continue;
//
//                AttendanceBaseInfoDTO movimiento = mapper.convertValue(base, AttendanceBaseInfoDTO.class);
//
//                // Insertar/actualizar en la tabla
//                EmpleadoAttendanceDTO bucket = tabla.get(personIdInt);
//                if (bucket == null) {
//                    bucket = new EmpleadoAttendanceDTO();
//                    bucket.setPersonInfo(personInfo);
//                    tabla.put(personIdInt, bucket);
//                }
//                bucket.getMovimientos().add(movimiento);
//            }
//
//            return tabla;
//
//        } catch (Exception e) {
//            throw new RuntimeException("Error procesando respuesta de Attendance (agrupado con empleado)", e);
//        }
//    }


//    public Hashtable<Integer, EmpleadoAttendanceDTO> attendanceAgrupadoConEmpleado(String jsonBody) {
//        String raw = attendanceReport(jsonBody); // reutiliza tu integración
//        ObjectMapper mapper = new ObjectMapper();
//        Hashtable<Integer, EmpleadoAttendanceDTO> tabla = new Hashtable<>();
//
//        try {
//            JsonNode root = mapper.readTree(raw);
//            JsonNode data = root.path("data");
//            JsonNode records = data.path("record");
//            if (!records.isArray()) return tabla;
//
//            for (JsonNode rec : records) {
//                JsonNode personInfoNode = rec.path("personInfo");
//                String personIdStr = personInfoNode.path("personID").asText(null);
//                if (personIdStr == null || personIdStr.isEmpty()) continue;
//
//                Integer personId;
//                try {
//                    personId = Integer.valueOf(personIdStr);
//                } catch (NumberFormatException nfe) {
//                    // si llegara alfanumérico, cambia a Hashtable<String,...>
//                    continue;
//                }
//
//                PersonInfoDTO personInfo = mapper.convertValue(personInfoNode, PersonInfoDTO.class);
//
//                JsonNode base = rec.path("attendanceBaseInfo");
//                if (base.isMissingNode() || base.isNull()) continue;
//
//                AttendanceMovimientoDTO mov = new AttendanceMovimientoDTO();
//                mov.setDate(rec.path("date").asText());                 // YYYY-MM-DD
//                mov.setBeginTime(base.path("beginTime").asText(""));    // puede venir vacío
//                mov.setEndTime(base.path("endTime").asText(""));        // puede venir vacío
//                mov.setAttendanceStatus(base.path("attendanceStatus").asText(""));
//
//                EmpleadoAttendanceDTO bucket = tabla.get(personId);
//                if (bucket == null) {
//                    bucket = new EmpleadoAttendanceDTO();
//                    bucket.setPersonInfo(personInfo);
//                    tabla.put(personId, bucket);
//                }
//                bucket.getMovimientos().add(mov);
//            }
//
//            return tabla;
//
//        } catch (Exception e) {
//            throw new RuntimeException("Error agrupando Attendance por empleado", e);
//        }
//    }

    /**
     * Devuelve la vigencia begin/end de UserInfo.
     * Mientras MOCK_USERINFO=true, usa datos simulados y NO llama al externo.
     * La llamada real queda comentada abajo para reactivarla cuando gustes.
     */
    private OffsetDateTime[] fetchUserInfoVigencia(Integer personId) {
        if (MOCK_USERINFO) {
            // ===== MOCK: valores hardcodeados por persona =====
            // Puedes ajustar estas fechas a lo que necesites probar.
            if (personId != null) {
                switch (personId) {
                    case 10: // Zuleica Montiel
                        return new OffsetDateTime[]{
                                odt("2025-07-01T00:00:00 06:00"),
                                odt("2025-09-30T23:59:59 06:00")
                        };
                    case 11: // Erick Flores
                        return new OffsetDateTime[]{
                                odt("2025-07-01T00:00:00 06:00"),
                                odt("2025-10-31T23:59:59 06:00")
                        };
                    default:
                        // Para personas sin preset, sin vigencia (no filtra)
                        return new OffsetDateTime[]{null, null};
                }
            }
            return new OffsetDateTime[]{null, null};
        }

        // ===== LLAMADA REAL (comentada por ahora) =====

        final String method = "POST";
        final String path = props.getPersonInfoPath();

        String sts = buildStringToSign(method, path);
        String signature = HmacUtil.generateSignature(sts, props.getAppSecret());

        HttpHeaders headers = buildSignedHeaders(signature);

        Map<String, Object> body = new HashMap<>();
        body.put("personId", String.valueOf(personId));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        String url = props.getBaseUrl() + path;

        ResponseEntity<Map> response =
                hikRestTemplate.exchange(url, HttpMethod.POST, entity, Map.class);

        Map respBody = response.getBody();
        if (respBody == null) return new OffsetDateTime[]{null, null};

        Object dataObj = respBody.get("data");
        if (!(dataObj instanceof Map)) return new OffsetDateTime[]{null, null};

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) dataObj;

        OffsetDateTime begin = odt((String) data.get("beginTime"));
        OffsetDateTime end   = odt((String) data.get("endTime"));

        return new OffsetDateTime[]{ begin, end };

        //return new OffsetDateTime[]{null, null};
    }


    /**
     * Normaliza cadenas tipo "2025-09-30T23:59:59 08:00" → OffsetDateTime válido
     * y devuelve solo la fecha (LocalDate).
     */
    private static LocalDate parseFecha(String isoWithSpaceOffset) {
        if (isoWithSpaceOffset == null || isoWithSpaceOffset.isBlank()) {
            throw new IllegalArgumentException("Fecha inválida: " + isoWithSpaceOffset);
        }
        return OffsetDateTime.parse(isoWithSpaceOffset.trim().replace(" ", "+")).toLocalDate();
    }


//    /**
//     * Orquestador:
//     * - Lee begin/end del body de Attendance.
//     * - Calcula días hábiles (con festivos).
//     * - Agrupa attendance por empleado (con fecha).
//     * - Por cada empleado:
//     *   * Busca EmpleadoEntity por hikVisionPersonId.
//     *   * Obtiene vigencia begin/end desde UserInfo.
//     *   * Recorre días hábiles dentro de vigencia:
//     *       - Sin marcaje => FALTA
//     *       - Con beginTime=> ENTRADA
//     *       - Con endTime=> SALIDA
//     *
//     * Retorna resumen (contadores).
//     */
//    @Transactional
//    public Map<String,Object> procesarAsistenciasDesdeAttendance(String attendanceJsonBody) {
//        try {
//            // (1) Rango del request (begin/end)
//            ObjectMapper mapper = new ObjectMapper();
//            JsonNode req = mapper.readTree(attendanceJsonBody);
//            JsonNode qi = req.path("attendanceReportRequest").path("queryInfo");
//
//            String begin = qi.path("beginTime").asText();
//            String end   = qi.path("endTime").asText();
//
//            LocalDate desdeLD = parseFecha(begin);
//            LocalDate hastaLD = parseFecha(end);
//
//            // convertir a Date para usar obtenerDiasHabiles(Date, Date)
//            Date desde = Date.from(desdeLD.atStartOfDay(ZoneId.systemDefault()).toInstant());
//            Date hasta = Date.from(hastaLD.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusSeconds(1).toInstant());
//
//            // (2) Días hábiles del rango
//            Map<String,Object> diasHabilesRes = obtenerDiasHabiles(desde, hasta);
//            @SuppressWarnings("unchecked")
//            List<LocalDate> diasHabiles = (List<LocalDate>) diasHabilesRes.get("diasHabiles");
//
//            // (3) Attendance agrupado por empleado (con fecha)
//            Hashtable<Integer, EmpleadoAttendanceDTO> porEmpleado =
//                    attendanceAgrupadoConEmpleado(attendanceJsonBody);
//
//            int insEntradas = 0, insSalidas = 0, insFaltas = 0, empleadosProcesados = 0;
//
//            for (Map.Entry<Integer, EmpleadoAttendanceDTO> e : porEmpleado.entrySet()) {
//                Integer personId = e.getKey();
//                EmpleadoAttendanceDTO bucket = e.getValue();
//
//                // 3.1 Empleado local
//                var empleadoOpt = empleadoRepository.findByHikVisionPersonId(personId);
//                if (empleadoOpt.isEmpty()) continue;
//                EmpleadoEntity emp = empleadoOpt.get();
//
//                // 3.2 Vigencia UserInfo
//                OffsetDateTime[] vig = fetchUserInfoVigencia(personId);
//                LocalDate vigDesde = vig[0] != null ? vig[0].toLocalDate() : null;
//                LocalDate vigHasta = vig[1] != null ? vig[1].toLocalDate() : null;
//
//                // 3.3 Indexar movimientos por fecha
//                Map<LocalDate, AttendanceMovimientoDTO> porFecha = new HashMap<>();
//                for (var mov : bucket.getMovimientos()) {
//                    if (mov.getDate() == null || mov.getDate().isBlank()) continue;
//                    porFecha.put(LocalDate.parse(mov.getDate()), mov);
//                }
//
//                // 3.4 Recorrer días hábiles y persistir
//                for (LocalDate dia : diasHabiles) {
//                    if (vigDesde != null && dia.isBefore(vigDesde)) continue;
//                    if (vigHasta != null && dia.isAfter(vigHasta)) continue;
//
//                    AttendanceMovimientoDTO mov = porFecha.get(dia);
//
//                    // Falta
//                    if (mov == null || ((mov.getBeginTime() == null || mov.getBeginTime().isBlank())
//                            && (mov.getEndTime() == null || mov.getEndTime().isBlank()))) {
//                        RegistroAsistenciaEntity r = new RegistroAsistenciaEntity();
//                        r.setEmpleado(emp);
//                        r.setNumeroEmpleado(emp.getNumeroEmpleado());
//                        r.setFechaInicio(dia);
//                        r.setFechaFin(dia);
//                        r.setTipoAsistenciaId(0);
//                        r.setTipoRegistro("FALTA");
//                        r.setMotivo("Ausencia detectada por attendance");
//                        r.setDescripcion("Sin marcaje en día hábil");
//                        registroAsistenciaRepository.save(r);
//                        insFaltas++;
//                        continue;
//                    }
//
//                    // Entrada
//                    if (mov.getBeginTime() != null && !mov.getBeginTime().isBlank()) {
//                        OffsetDateTime odt = OffsetDateTime.parse(mov.getBeginTime().replace(" ", ""));
//                        RegistroAsistenciaEntity r = new RegistroAsistenciaEntity();
//                        r.setEmpleado(emp);
//                        r.setNumeroEmpleado(emp.getNumeroEmpleado());
//                        r.setFechaInicio(dia);
//                        r.setHoraInicio(odt.toLocalTime());
//                        r.setTipoAsistenciaId(1);
//                        r.setTipoRegistro("ENTRADA");
//                        r.setDescripcion("Marcaje de entrada (attendance)");
//                        registroAsistenciaRepository.save(r);
//                        insEntradas++;
//                    }
//
//                    // Salida
//                    if (mov.getEndTime() != null && !mov.getEndTime().isBlank()) {
//                        OffsetDateTime odt = OffsetDateTime.parse(mov.getEndTime().replace(" ", ""));
//                        RegistroAsistenciaEntity r = new RegistroAsistenciaEntity();
//                        r.setEmpleado(emp);
//                        r.setNumeroEmpleado(emp.getNumeroEmpleado());
//                        r.setFechaFin(dia);
//                        r.setHoraFin(odt.toLocalTime());
//                        r.setTipoAsistenciaId(2);
//                        r.setTipoRegistro("SALIDA");
//                        r.setDescripcion("Marcaje de salida (attendance)");
//                        registroAsistenciaRepository.save(r);
//                        insSalidas++;
//                    }
//                }
//
//                empleadosProcesados++;
//            }
//
//            Map<String,Object> resumen = new HashMap<>();
//            resumen.put("empleadosProcesados", empleadosProcesados);
//            resumen.put("entradasInsertadas", insEntradas);
//            resumen.put("salidasInsertadas", insSalidas);
//            resumen.put("faltasInsertadas", insFaltas);
//            return resumen;
//
//        } catch (Exception ex) {
//            throw new RuntimeException("Error procesando e insertando asistencias desde attendance", ex);
//        }
//    }

    private OffsetDateTime odt(String s) {
        if (s == null || s.isBlank()) return null;
        return OffsetDateTime.parse(s.trim().replace(" ", "+"));
    }

    // Lee data.record y devuelve {minDate, maxDate} como LocalDate[]
    private LocalDate[] rangoDeRespuestaSimulada(String simulatedBody) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(simulatedBody);
            JsonNode records = root.path("data").path("record");
            if (!records.isArray() || records.size() == 0) return null;

            LocalDate min = null, max = null;
            for (JsonNode rec : records) {
                String d = rec.path("date").asText(null);
                if (d == null || d.isBlank()) continue;
                LocalDate ld = LocalDate.parse(d);
                if (min == null || ld.isBefore(min)) min = ld;
                if (max == null || ld.isAfter(max))  max = ld;
            }
            if (min == null || max == null) return null;
            return new LocalDate[]{min, max};
        } catch (Exception e) {
            return null;
        }
    }


    public Hashtable<Integer, EmpleadoAttendanceDTO> attendanceAgrupadoConEmpleado(String jsonBody) {
        ObjectMapper mapper = new ObjectMapper();
        String raw = jsonBody;

        try {
            JsonNode probe = mapper.readTree(jsonBody);

            // Respuesta si trae top-level code o data.record
            boolean tieneCodeTopLevel = probe.has("code");
            boolean esRespuesta = (probe.has("data") && probe.path("data").has("record")) || tieneCodeTopLevel;

            if (!esRespuesta) {
                // Es solicitud → consultar TODAS las páginas al externo
                raw = attendanceReportAllPages(jsonBody);
                probe = mapper.readTree(raw);
                tieneCodeTopLevel = probe.has("code");
            }

            // Validar code (si viene)
            String code = tieneCodeTopLevel ? probe.path("code").asText("0") : "0";
            if (!"0".equals(code)) {
                String msg = probe.has("msg") ? probe.path("msg").asText("") : "";
                // NO logueamos aquí: dejamos que el orquestador (procesarAsistencias...) lo registre en su bitácora
                throw new AttendanceCodeException(code, msg);
            }

            // Si no hay data.record, devolvemos vacío sin error
            JsonNode records = probe.path("data").path("record");
            if (!records.isArray()) {
                return new Hashtable<>();
            }

            // Construir la tabla agrupada por personID
            Hashtable<Integer, EmpleadoAttendanceDTO> tabla = new Hashtable<>();

            for (JsonNode rec : records) {
                JsonNode personInfoNode = rec.path("personInfo");
                String personIdStr = personInfoNode.path("personID").asText(null);
                if (personIdStr == null || personIdStr.isEmpty()) continue;

                Integer personId;
                try { personId = Integer.valueOf(personIdStr); } catch (NumberFormatException nfe) { continue; }

                PersonInfoDTO personInfo = mapper.convertValue(personInfoNode, PersonInfoDTO.class);

                JsonNode base = rec.path("attendanceBaseInfo");
                if (base.isMissingNode() || base.isNull()) continue;

                AttendanceMovimientoDTO mov = new AttendanceMovimientoDTO();
                mov.setDate(rec.path("date").asText());
                mov.setBeginTime(base.path("beginTime").asText(""));
                mov.setEndTime(base.path("endTime").asText(""));
                mov.setAttendanceStatus(base.path("attendanceStatus").asText(""));

                EmpleadoAttendanceDTO bucket = tabla.get(personId);
                if (bucket == null) {
                    bucket = new EmpleadoAttendanceDTO();
                    bucket.setPersonInfo(personInfo);
                    tabla.put(personId, bucket);
                }
                bucket.getMovimientos().add(mov);
            }

            return tabla;

        } catch (AttendanceCodeException ace) {
            // Re-lanzamos para que el orquestador lo maneje y loguee 1 sola fila
            throw ace;
        } catch (Exception e) {
            throw new RuntimeException("Error agrupando Attendance por empleado: " + e.getMessage(), e);
        }
    }

    @Transactional
    public Map<String, Object> procesarAsistenciasDesdeAttendance(Long idUsuario, String attendanceJsonBody) {
        long t0 = System.nanoTime();
        final LocalDate FECHA_SINCRONIZACION = LocalDate.now(ZoneId.systemDefault());

        // Bitácora inicial (con tu usuario)
        InfoSincroniacionRelojChecador log = new InfoSincroniacionRelojChecador();
        log.setIdUsuario(idUsuario);
        log.setFechaSincronizacion(LocalDateTime.now());
        log.setEstatus("EN_PROCESO");
        log.setNumeroEmpleadosProcesados(0);
        log.setNumeroRegistrosInsertados(0);
        log.setTiempoProceso(0.0);
        log = infoSyncRepo.save(log);

        // Nombres legibles por tipo (Inasistencia = 10)
        final Map<Integer, String> TIPO_NOMBRE = new LinkedHashMap<>();
        TIPO_NOMBRE.put(16, "NORMAL");
        TIPO_NOMBRE.put(17, "RETARDO");
        TIPO_NOMBRE.put(18, "SALIDA_TEMPRANA");
        TIPO_NOMBRE.put(10, "INASISTENCIA");
        TIPO_NOMBRE.put(20, "RETARDO_Y_SALIDA_TEMPRANA");
        TIPO_NOMBRE.put(21, "DIA_FESTIVO");
        TIPO_NOMBRE.put(22, "NO_PROGRAMADO");
        TIPO_NOMBRE.put(8,  "ENTRADA");
        TIPO_NOMBRE.put(14, "SALIDA");

        try {
            // ===== Determinar si el cuerpo es respuesta simulada y armar 'consulta' corta =====
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(attendanceJsonBody);

            boolean tieneCodeTopLevel = root.has("code");
            boolean esRespuestaSimulada =
                    (root.has("data") && root.path("data").has("record")) || tieneCodeTopLevel;

            LocalDate desdeLD = null, hastaLD = null;
            String consultaStr = null;

            if (esRespuestaSimulada) {
                if (root.has("data") && root.path("data").has("record")) {
                    LocalDate[] rango = rangoDeRespuestaSimulada(attendanceJsonBody);
                    if (rango != null) {
                        desdeLD = rango[0]; hastaLD = rango[1];
                        consultaStr = String.format("%s - %s", desdeLD, hastaLD);
                    }
                } else {
                    // respuesta code-only
                    String code = root.path("code").asText(null);
                    consultaStr = "simulada code=" + code;
                }
            } else {
                JsonNode qi = root.path("attendanceReportRequest").path("queryInfo");
                if (qi.isMissingNode() || !qi.has("beginTime") || !qi.has("endTime")) {
                    throw new IllegalArgumentException("El body debe incluir attendanceReportRequest.queryInfo.beginTime y endTime.");
                }
                String beginRaw = qi.path("beginTime").asText();
                String endRaw   = qi.path("endTime").asText();
                desdeLD = parseFecha(beginRaw);
                hastaLD = parseFecha(endRaw);
                consultaStr = String.format("%s - %s", beginRaw, endRaw);
            }

            if (consultaStr != null) {
                if (consultaStr.length() > 200) consultaStr = consultaStr.substring(0, 200);
                log.setConsulta(consultaStr);
                infoSyncRepo.save(log);
            }

            // Días hábiles (si hay rango)
            List<LocalDate> diasHabiles = Collections.emptyList();
            if (desdeLD != null && hastaLD != null) {
                Date desde = Date.from(desdeLD.atStartOfDay(ZoneId.systemDefault()).toInstant());
                Date hasta = Date.from(hastaLD.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusSeconds(1).toInstant());
                Map<String,Object> diasHabilesRes = obtenerDiasHabiles(desde, hasta);
                @SuppressWarnings("unchecked")
                List<LocalDate> dh = (List<LocalDate>) diasHabilesRes.get("diasHabiles");
                diasHabiles = (dh != null) ? dh : Collections.emptyList();
            }

            // ===== Agrupar (puede lanzar AttendanceCodeException si code != "0") =====
            Hashtable<Integer, EmpleadoAttendanceDTO> porEmpleado = attendanceAgrupadoConEmpleado(attendanceJsonBody);

            // Si llegó aquí y la tabla está vacía, cerrar EXITOSA 0/0 (pudo ser respuesta sin records).
            if (porEmpleado.isEmpty()) {
                long tEnd = System.nanoTime();
                double secs = (tEnd - t0) / 1_000_000_000.0;

                log.setEstatus("EXITOSA");
                log.setNumeroEmpleadosProcesados(0);
                log.setNumeroRegistrosInsertados(0);
                log.setTiempoProceso(secs);
                infoSyncRepo.save(log);

                Map<String, Object> resumenVacio = new LinkedHashMap<>();
                resumenVacio.put("sincronizacionId", log.getId());
                resumenVacio.put("tiempoProcesoSeg", secs);
                resumenVacio.put("empleadosProcesados", 0);
                resumenVacio.put("duplicadosSaltados", 0);
                resumenVacio.put("consulta", log.getConsulta());
                Map<String,Integer> cero = new LinkedHashMap<>();
                for (String n : List.of("NORMAL","RETARDO","SALIDA_TEMPRANA","INASISTENCIA","RETARDO_Y_SALIDA_TEMPRANA","DIA_FESTIVO","NO_PROGRAMADO","ENTRADA","SALIDA")) {
                    cero.put(n, 0);
                }
                resumenVacio.put("insertadosPorTipoAsistencia", cero);
                resumenVacio.put("registrosTotalesInsertados", 0);
                return resumenVacio;
            }

            // ===== Contadores y procesamiento normal =====
            int empleadosProcesados = 0;
            AtomicInteger duplicadosSaltados = new AtomicInteger(0);
            Map<Integer, Integer> insertadosPorTipo = new LinkedHashMap<>();
            for (Integer tipo : TIPO_NOMBRE.keySet()) insertadosPorTipo.put(tipo, 0);

            for (Map.Entry<Integer, EmpleadoAttendanceDTO> e : porEmpleado.entrySet()) {
                Integer personId = e.getKey();
                EmpleadoAttendanceDTO bucket = e.getValue();

                var empleadoOpt = empleadoRepository.findByHikVisionPersonId(personId);
                if (empleadoOpt.isEmpty()) continue;
                EmpleadoEntity emp = empleadoOpt.get();
                String numeroEmpleado = emp.getNumeroEmpleado();

                LocalDate vigDesde = null, vigHasta = null;
                if (!esRespuestaSimulada) {
                    OffsetDateTime[] vig = fetchUserInfoVigencia(personId);
                    vigDesde = vig[0] != null ? vig[0].toLocalDate() : null;
                    vigHasta = vig[1] != null ? vig[1].toLocalDate() : null;
                }

                Map<LocalDate, AttendanceMovimientoDTO> porFecha = new HashMap<>();
                for (var mov : bucket.getMovimientos()) {
                    if (mov.getDate() == null || mov.getDate().isBlank()) continue;
                    porFecha.put(LocalDate.parse(mov.getDate()), mov);
                }

                BiFunction<RegistroAsistenciaEntity, Integer, Boolean> tryInsert = (registro, tipoAsistenciaId) -> {
                    LocalTime hi = registro.getHoraInicio();
                    LocalTime hf = registro.getHoraFin();
                    boolean existe = registroAsistenciaRepository
                            .existsByNumeroEmpleadoAndFechaInicioAndFechaFinAndTipoAsistenciaIdAndHoraInicioAndHoraFin(
                                    numeroEmpleado,
                                    registro.getFechaInicio(),
                                    registro.getFechaFin(),
                                    tipoAsistenciaId,
                                    hi,
                                    hf
                            );
                    if (existe) { duplicadosSaltados.incrementAndGet(); return false; }
                    registroAsistenciaRepository.save(registro);
                    insertadosPorTipo.merge(tipoAsistenciaId, 1, Integer::sum);
                    return true;
                };

                if (diasHabiles.isEmpty()) continue;

                for (LocalDate dia : diasHabiles) {
                    if (vigDesde != null && dia.isBefore(vigDesde)) continue;
                    if (vigHasta != null && dia.isAfter(vigHasta)) continue;

                    AttendanceMovimientoDTO mov = porFecha.get(dia);
                    String beginTime = (mov != null ? mov.getBeginTime() : null);
                    String endTime   = (mov != null ? mov.getEndTime()   : null);
                    String status    = (mov != null ? mov.getAttendanceStatus() : null);

                    boolean tieneBegin = (beginTime != null && !beginTime.isBlank());
                    boolean tieneEnd   = (endTime   != null && !endTime.isBlank());
                    boolean insertoSalidaPorStatus8 = false;

                    if (status != null && !status.isBlank()) {
                        int tipoId;
                        switch (status) {
                            case "1": tipoId = 16; break; // NORMAL
                            case "2": tipoId = 17; break; // LATE
                            case "3": tipoId = 18; break; // EARLY LEAVE
                            case "4": tipoId = 10; break; // INASISTENCIA
                            case "5": tipoId = 20; break; // LATE AND EARLY LEAVE
                            case "6": tipoId = 21; break; // HOLIDAY
                            case "7": tipoId = 22; break; // UNSCHEDULED
                            case "8": tipoId = 14; break; // LEAVE -> SALIDA
                            default:  tipoId = 16;  break; // fallback
                        }

                        if ("8".equals(status)) {
                            if (!tieneEnd) {
                                RegistroAsistenciaEntity r = new RegistroAsistenciaEntity();
                                r.setEmpleado(emp);
                                r.setNumeroEmpleado(numeroEmpleado);
                                r.setFechaFin(dia);
                                r.setTipoAsistenciaId(tipoId);
                                r.setDescripcion("Clasificación LEAVE (attendanceStatus=8)");
                                r.setTipoRegistroId(1);
                                r.setFecha(FECHA_SINCRONIZACION);
                                if (tryInsert.apply(r, tipoId)) insertoSalidaPorStatus8 = true;
                            }
                        } else if ("4".equals(status)) {
                            boolean yaHayAlgoEseDia =
                                    registroAsistenciaRepository.existsAnyByNumeroEmpleadoAndDia(numeroEmpleado, dia);
                            if (!yaHayAlgoEseDia) {
                                RegistroAsistenciaEntity r = new RegistroAsistenciaEntity();
                                r.setEmpleado(emp);
                                r.setNumeroEmpleado(numeroEmpleado);
                                r.setFechaInicio(dia);
                                r.setFechaFin(dia);
                                r.setTipoAsistenciaId(10);
                                r.setMotivo("Inasistencia (attendanceStatus=4)");
                                r.setDescripcion("Ausencia reportada por attendanceStatus");
                                r.setTipoRegistroId(1);
                                r.setFecha(FECHA_SINCRONIZACION);
                                tryInsert.apply(r, 10);
                            }
                        } else {
                            RegistroAsistenciaEntity r = new RegistroAsistenciaEntity();
                            r.setEmpleado(emp);
                            r.setNumeroEmpleado(numeroEmpleado);
                            r.setFechaInicio(dia);
                            r.setFechaFin(dia);
                            r.setTipoAsistenciaId(tipoId);
                            r.setDescripcion("Clasificación de asistencia (attendanceStatus=" + status + ")");
                            r.setTipoRegistroId(1);
                            r.setFecha(FECHA_SINCRONIZACION);
                            tryInsert.apply(r, tipoId);
                        }
                    }

                    if (tieneBegin) {
                        OffsetDateTime odt = OffsetDateTime.parse(beginTime.trim().replace(" ", "+"));
                        RegistroAsistenciaEntity r = new RegistroAsistenciaEntity();
                        r.setEmpleado(emp);
                        r.setNumeroEmpleado(numeroEmpleado);
                        r.setFechaInicio(dia);
                        r.setHoraInicio(odt.toLocalTime());
                        r.setTipoAsistenciaId(8);
                        r.setDescripcion("Marcaje de entrada (attendance)");
                        r.setTipoRegistroId(1);
                        r.setFecha(FECHA_SINCRONIZACION);
                        tryInsert.apply(r, 8);
                    }

                    if (tieneEnd && !insertoSalidaPorStatus8) {
                        OffsetDateTime odt = OffsetDateTime.parse(endTime.trim().replace(" ", "+"));
                        RegistroAsistenciaEntity r = new RegistroAsistenciaEntity();
                        r.setEmpleado(emp);
                        r.setNumeroEmpleado(numeroEmpleado);
                        r.setFechaFin(dia);
                        r.setHoraFin(odt.toLocalTime());
                        r.setTipoAsistenciaId(14);
                        r.setDescripcion("Marcaje de salida (attendance)");
                        r.setTipoRegistroId(1);
                        r.setFecha(FECHA_SINCRONIZACION);
                        tryInsert.apply(r, 14);
                    }

                    if ((status == null || status.isBlank()) && !tieneBegin && !tieneEnd) {
                        boolean yaHayAlgoEseDia =
                                registroAsistenciaRepository.existsAnyByNumeroEmpleadoAndDia(numeroEmpleado, dia);
                        if (!yaHayAlgoEseDia) {
                            RegistroAsistenciaEntity r = new RegistroAsistenciaEntity();
                            r.setEmpleado(emp);
                            r.setNumeroEmpleado(numeroEmpleado);
                            r.setFechaInicio(dia);
                            r.setFechaFin(dia);
                            r.setTipoAsistenciaId(10);
                            r.setMotivo("Inasistencia detectada sin marcajes");
                            r.setDescripcion("Sin marcaje en día hábil");
                            r.setTipoRegistroId(1);
                            r.setFecha(FECHA_SINCRONIZACION);
                            tryInsert.apply(r, 10);
                        }
                    }
                }

                empleadosProcesados++;
            }

            // Cierre OK
            long t1 = System.nanoTime();
            double segundos = (t1 - t0) / 1_000_000_000.0;
            int totalRegistros = insertadosPorTipo.values().stream().mapToInt(Integer::intValue).sum();

            log.setEstatus("EXITOSA");
            log.setNumeroEmpleadosProcesados(empleadosProcesados);
            log.setNumeroRegistrosInsertados(totalRegistros);
            log.setTiempoProceso(segundos);
            infoSyncRepo.save(log);

            Map<String, Object> resumen = new LinkedHashMap<>();
            resumen.put("sincronizacionId", log.getId());
            resumen.put("tiempoProcesoSeg", segundos);
            resumen.put("empleadosProcesados", empleadosProcesados);
            resumen.put("duplicadosSaltados", duplicadosSaltados.get());
            resumen.put("consulta", log.getConsulta());

            Map<String, Integer> desglosePorTipo = new LinkedHashMap<>();
            for (Map.Entry<Integer, Integer> it : insertadosPorTipo.entrySet()) {
                String nombre = TIPO_NOMBRE.getOrDefault(it.getKey(), "TIPO_" + it.getKey());
                desglosePorTipo.put(nombre, it.getValue());
            }
            resumen.put("insertadosPorTipoAsistencia", desglosePorTipo);
            resumen.put("registrosTotalesInsertados", totalRegistros);

            return resumen;

        } catch (AttendanceCodeException ace) {
            long t1 = System.nanoTime();
            double segundos = (t1 - t0) / 1_000_000_000.0;

            String est = "ERROR@attendance(code!=0)";
            String consulta = ("code=" + ace.code + (ace.msg == null || ace.msg.isBlank() ? "" : ", " + ace.msg));
            if (consulta.length() > 200) consulta = consulta.substring(0, 200);

            log.setEstatus(est);
            log.setConsulta(consulta);
            log.setNumeroEmpleadosProcesados(0);
            log.setNumeroRegistrosInsertados(0);
            log.setTiempoProceso(segundos);
            infoSyncRepo.save(log);

            //Respuesta con contadores
            Map<String, Object> resumenError = new LinkedHashMap<>();
            resumenError.put("sincronizacionId", log.getId());
            resumenError.put("tiempoProcesoSeg", segundos);
            resumenError.put("empleadosProcesados", 0);
            resumenError.put("duplicadosSaltados", 0);
            resumenError.put("consulta", log.getConsulta());
            resumenError.put("error", true);
            resumenError.put("errorCode", ace.code);
            resumenError.put("errorMsg", ace.msg);
            Map<String,Integer> cero = new LinkedHashMap<>();
            for (String n : List.of("NORMAL","RETARDO","SALIDA_TEMPRANA","INASISTENCIA","RETARDO_Y_SALIDA_TEMPRANA","DIA_FESTIVO","NO_PROGRAMADO","ENTRADA","SALIDA")) {
                cero.put(n, 0);
            }
            resumenError.put("insertadosPorTipoAsistencia", cero);
            resumenError.put("registrosTotalesInsertados", 0);
            return resumenError;

        } catch (Exception ex) {
            long t1 = System.nanoTime();
            double segundos = (t1 - t0) / 1_000_000_000.0;

            log.setEstatus("ERROR@procesarAsistencias");
            String c = "fallo procesarAsistenciasDesdeAttendance";
            if (c.length() > 200) c = c.substring(0, 200);
            log.setConsulta(c);
            log.setTiempoProceso(segundos);
            infoSyncRepo.save(log);

            // Tu helper minimal ya deja una nota breve
            marcarLogComoError(log, "procesarAsistenciasDesdeAttendance", ex, null, segundos);

            throw new RuntimeException("procesarAsistenciasDesdeAttendance falló: " + ex.getMessage(), ex);
        }
    }


    public Map<String, Object> getInfoSincronizacion(
            String desde, String hasta, Integer page, Integer size
    ) {
        // Defaults: últimos 10, página 0, orden id DESC
        int pg = (page == null || page < 0) ? 0 : page;
        int sz = (size == null || size <= 0) ? 10 : size;
        Pageable pageable = PageRequest.of(pg, sz, Sort.by(Sort.Direction.DESC, "id"));

        Page<InfoSincroniacionRelojChecador> pageResult;

        // Si hay filtro de fechas (formato recomendado: yyyy-MM-dd)
        if ((desde != null && !desde.isBlank()) || (hasta != null && !hasta.isBlank())) {
            // Normalizamos los límites del rango
            LocalDateTime start = null;
            LocalDateTime end   = null;

            if (desde != null && !desde.isBlank()) {
                // desde 00:00:00
                start = LocalDate.parse(desde).atStartOfDay();
            }
            if (hasta != null && !hasta.isBlank()) {
                // hasta 23:59:59.999999999
                end = LocalDate.parse(hasta).plusDays(1).atStartOfDay().minusNanos(1);
            }

            // Si falta un extremo, lo abrimos
            if (start == null) start = LocalDate.of(1970,1,1).atStartOfDay();
            if (end == null)   end   = LocalDate.of(2099,12,31).plusDays(1).atStartOfDay().minusNanos(1);

            pageResult = infoSyncRepo.findByFechaSincronizacionBetween(start, end, pageable);
        } else {
            // Sin filtro → trae últimos N
            pageResult = infoSyncRepo.findAll(pageable);
        }

        // Convertir la página en una lista enriquecida con el nombre del usuario
        List<Map<String, Object>> contentWithUser = new ArrayList<>();

        for (InfoSincroniacionRelojChecador sync : pageResult.getContent()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", sync.getId());
            row.put("idUsuario", sync.getIdUsuario());
            row.put("fechaSincronizacion", sync.getFechaSincronizacion());
            row.put("estatus", sync.getEstatus());
            row.put("numeroEmpleadosProcesados", sync.getNumeroEmpleadosProcesados());
            row.put("numeroRegistrosInsertados", sync.getNumeroRegistrosInsertados());
            row.put("tiempoProceso", sync.getTiempoProceso());
            row.put("consulta", sync.getConsulta());

            //  Resolver nombre de usuario
            String nombreUsuario = "Automático Reloj Checador";
            if (sync.getIdUsuario() != null) {
                // Buscar el nombre en tu tabla de usuarios (ajusta al repositorio correcto)
                Optional<UsuarioRegistrado> usuarioOpt = usuarioRegistradoRepository.findById(sync.getIdUsuario());
                if (usuarioOpt.isPresent() && usuarioOpt.get().getNombre() != null) {
                    nombreUsuario = usuarioOpt.get().getNombre();
                }
            }
            row.put("nombreUsuario", nombreUsuario);

            contentWithUser.add(row);
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("content", contentWithUser);
        resp.put("page", pageResult.getNumber());
        resp.put("size", pageResult.getSize());
        resp.put("totalElements", pageResult.getTotalElements());
        resp.put("totalPages", pageResult.getTotalPages());
        resp.put("sort", "id,DESC");

        return resp;
    }

    // HikVision attendanceStatus (string) -> tu tipoAsistenciaId (int)
    private static final Map<String, Integer> STATUS_TO_TIPO_ASISTENCIA = Map.of(
            "1", 16, // NORMAL
            "2", 17, // LATE
            "3", 18, // EARLY LEAVE
            "4", 10, // ABSENT
            "5", 20, // LATE AND EARLY LEAVE
            "6", 21, // HOLIDAY
            "7", 22, // UNSCHEDULED
            "8", 14  // LEAVE -> SALIDA
    );

    // === Helpers para logs

    private static String stacktraceCorto(Throwable t, int maxChars) {
        if (t == null) return null;
        java.io.StringWriter sw = new java.io.StringWriter();
        t.printStackTrace(new java.io.PrintWriter(sw));
        String s = sw.toString();
        return s.length() > maxChars ? s.substring(0, maxChars) : s;
    }

    private static String trunc(String s, int max) {
        if (s == null) return null;
        return s.length() > max ? s.substring(0, max) : s;
    }

    private void registrarErrorAdhoc(Long idUsuario,
                                     String origen,
                                     String mensaje,
                                     Throwable ex,
                                     String payloadSample) {
        InfoSincroniacionRelojChecador row = new InfoSincroniacionRelojChecador();
        row.setIdUsuario(idUsuario);
        row.setFechaSincronizacion(java.time.LocalDateTime.now());

        // Estatus ultra corto (sin stack ni payload)
        row.setEstatus(cut("ERROR@" + (origen != null ? origen : "N/A"), MAX_COL_LEN));

        // Descripción mínima en 'consulta'
        row.setConsulta(miniDesc(origen, mensaje));

        // Cifras por default
        row.setTiempoProceso(0.0);
        row.setNumeroEmpleadosProcesados(0);
        row.setNumeroRegistrosInsertados(0);

        infoSyncRepo.save(row);
    }

    private void marcarLogComoError(InfoSincroniacionRelojChecador logRow,
                                    String origen,
                                    Throwable ex,
                                    String payloadSample,
                                    double segundos) {
        logRow.setEstatus(cut("ERROR@" + (origen != null ? origen : "N/A"), MAX_COL_LEN));

        // NO concatenes eternamente
        String msg = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "Error";
        logRow.setConsulta(miniDesc(origen, msg));

        logRow.setTiempoProceso(segundos);
        infoSyncRepo.save(logRow);
    }

    private static final int MAX_COL_LEN = 200;

    private static String cut(String s, int max) {
        if (s == null) return null;
        return s.length() > max ? s.substring(0, max) : s;
    }

    // Arma una descripción ultra corta: prioriza code y msg; no incluye stack ni payload
    private static String miniDesc(String origen, String mensaje) {
        String o = (origen != null ? origen : "N/A");
        String m = (mensaje != null ? mensaje : "");
        String s = "origen=" + o + ", msg=" + m;
        return cut(s.replace("\n", " ").replace("\r", " "), MAX_COL_LEN);
    }

    /**
     * Llama al servicio de Attendance paginando todas las hojas hasta que data.nextPage == "0".
     * Recibe el body ORIGINAL de solicitud (attendanceReportRequest) y devuelve un JSON consolidado:
     * {
     *   "code":"0",
     *   "msg":"Success",
     *   "data": { "nextPage":"0", "pageNo":"<ultima>", "pageSize":"<usada>", "record":[ ...todas... ] }
     * }
     * Si alguna página regresa code != "0", registra log minimalista y devuelve ESA respuesta de error.
     */
    private String attendanceReportAllPages(String jsonBody) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonBody);

            // Debe ser un REQUEST (no respuesta). attendanceAgrupadoConEmpleado solo llama aquí en ese caso.
            JsonNode reqNode = root.path("attendanceReportRequest");
            if (reqNode.isMissingNode() || reqNode.isNull()) {
                throw new IllegalArgumentException("attendanceReportAllPages requiere attendanceReportRequest en el body.");
            }

            // Config base de paginación
            final int PAGE_SIZE = 100;
            int pageNo = 1;
            boolean haySiguiente = true;

            // Array acumulador de records
            ArrayNode acumulado = mapper.createArrayNode();

            // Guardar últimos metadatos vistos (opcionales)
            String lastPageSizeStr = String.valueOf(PAGE_SIZE);

            while (haySiguiente) {
                // Clonar y setear pageNo/pageSize en el request
                ObjectNode reqClonado = ((ObjectNode) reqNode).deepCopy();
                reqClonado.put("pageNo", pageNo);
                reqClonado.put("pageSize", PAGE_SIZE);

                ObjectNode bodyOut = mapper.createObjectNode();
                bodyOut.set("attendanceReportRequest", reqClonado);
                String bodyFinal = mapper.writeValueAsString(bodyOut);

                // Firmar y enviar
                final String method = "POST";
                final String path = props.getAttendancePath();

                String stringToSign = buildStringToSign(method, path);
                String signature    = HmacUtil.generateSignature(stringToSign, props.getAppSecret());

                HttpHeaders headers = buildSignedHeaders(signature);
                HttpEntity<String> entity = new HttpEntity<>(bodyFinal, headers);
                String url = props.getBaseUrl() + path;

                ResponseEntity<String> resp = hikRestTemplate.exchange(url, HttpMethod.POST, entity, String.class);
                String raw = resp.getBody();

                // Parsear respuesta de esta página
                JsonNode pageJson = mapper.readTree(raw);
                String code = pageJson.path("code").asText("0");

                // Si no es éxito, registrar log minimalista y devolver tal cual
                if (!"0".equals(code)) {
                    String msg = pageJson.has("msg") ? pageJson.path("msg").asText("") : "";
                    registrarErrorAdhoc(
                            null,
                            "attendanceReportAllPages(code!=0)",
                            "code=" + code + (msg.isBlank() ? "" : ", " + msg),
                            null,
                            null
                    );
                    return raw; // devolvemos la respuesta de error del proveedor
                }

                // Éxito: acumular records de esta página (si hay)
                JsonNode data = pageJson.path("data");
                JsonNode records = data.path("record");
                if (records.isArray()) {
                    for (JsonNode r : records) {
                        acumulado.add(r);
                    }
                }

                // nextPage: "1" => hay otra página; "0" => última
                String nextPage = data.path("nextPage").asText("0");
                lastPageSizeStr = data.has("pageSize") ? data.path("pageSize").asText(String.valueOf(PAGE_SIZE)) : String.valueOf(PAGE_SIZE);

                haySiguiente = "1".equals(nextPage);
                pageNo++;
            }

            ObjectNode dataConsolidada = mapper.createObjectNode();
            dataConsolidada.put("nextPage", "0");
            dataConsolidada.put("pageNo", String.valueOf(pageNo - 1));
            dataConsolidada.put("pageSize", lastPageSizeStr);
            dataConsolidada.set("record", acumulado);

            ObjectNode out = mapper.createObjectNode();
            out.put("code", "0");
            out.put("msg", "Success");
            out.set("data", dataConsolidada);

            return mapper.writeValueAsString(out);

        } catch (Exception ex) {
            // Si algo interno truena, encapsulamos como runtime con mensaje claro
            throw new RuntimeException("attendanceReportAllPages falló: " + ex.getMessage(), ex);
        }
    }
    private static class AttendanceCodeException extends RuntimeException {
        final String code;
        final String msg;
        AttendanceCodeException(String code, String msg) {
            super("Attendance code=" + code + (msg == null || msg.isBlank() ? "" : (", " + msg)));
            this.code = code; this.msg = msg;
        }
    }

}

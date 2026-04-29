package rh.api.sistema.configuracion.nomina_motor_calculo_reportes;

import com.google.gson.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.constantes.TipoNota;
import rh.api.sistema.configuracion.movimientosrevisionnomina.MovimientosRevisionNominaService;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorJobStatusDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorJobStatusService;
import rh.api.sistema.configuracion.nomina_motor_calculo.service.NominaMotorTotalesService;
import rh.api.sistema.configuracion.nomina_motor_calculo_reportes.utilities.LocalDateTimeAdapter;
import rh.api.sistema.configuracion.nomina_motor_cheques.ChequeStatus;
import rh.api.sistema.configuracion.nomina_motor_conceptos.ConceptosService;
import rh.api.sistema.configuracion.notas.NotasService;
import rh.core.persistence.model.MotorNominaPercepcionEntity;
import rh.core.persistence.model.MovimientosRevisionNominaEntity;
import rh.core.persistence.model.NominaMotorChequeEntity;
import rh.core.persistence.model.NotaEntity;
import rh.core.persistence.repository.NominaMotorChequeRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class CalculoNominaReportesService {

    @Autowired
    private NominaMotorTotalesService nominaMotorTotalesService;

    @Autowired
    private NominaMotorJobStatusService jobStatusService;

    @Autowired
    private ConceptosService percepcionService;

    @Autowired
    private NotasService notasService;

    @Autowired
    private NominaMotorChequeRepository chequeRepository;

    @Autowired
    private MovimientosRevisionNominaService movimientosRevisionNominaService;

    private final Gson gson;

    List<MotorNominaPercepcionEntity> percepciones;

    public CalculoNominaReportesService() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
    }

    public JsonObject getListaTotalesCalculoNomina(String jobId) {
        try {
            percepciones = percepcionService.getAllConcept();

            List<NominaMotorTotalesDTO> totales = nominaMotorTotalesService.findAllByJobId(jobId);

            NominaMotorJobStatusDTO jobStatusDTO = jobStatusService.getJobStatus(jobId);

            Integer quincenaProceso = jobStatusDTO.getNumeroQuincena();

            List<MovimientosRevisionNominaEntity> incidencias = movimientosRevisionNominaService.getMovimientosRevisionPorPeriodo(quincenaProceso);

            JsonArray empleadosJson = gson.toJsonTree(totales).getAsJsonArray();
            return construirRespuestaConTotales(empleadosJson, jobStatusDTO, incidencias, jobId);
        } catch (Exception e) {
            e.printStackTrace();
            return new JsonObject();
        }
    }

    private JsonObject construirRespuestaConTotales(JsonArray empleadosJson, NominaMotorJobStatusDTO jobStatusDTO, List<MovimientosRevisionNominaEntity> incidencias,
            String jobId) {
        Map<String, JsonObject> titulosMap = construirMapaTitulos__02(empleadosJson);
        List<String> clavesOrdenadas = titulosMap.keySet().stream()
                .sorted()
                .toList();

        List<NotaEntity> notas = notasService.obtenerNotasPorJobId(jobId, TipoNota.CORRECCION_PAGOS.getId());
        List<NominaMotorChequeEntity> cheques = chequeRepository.findByJobStatus_JobId(jobId);

        empleadosJson.forEach(empleado -> {
            JsonObject empleadoObj = empleado.getAsJsonObject();
            JsonElement elem = empleadoObj.get("numeroEmpleado");
            Integer idEmpleado = empleadoObj.get("empleadoId").getAsInt();
            Integer idPlaza = empleadoObj.get("plazaId").getAsInt();
            Long id = empleadoObj.get("id").getAsLong();
            // Integer idTramiteEmpleado = empleadoObj.get("idNumeroEmpleado").getAsInt();
            // System.out.println("numeroEmpleadoelem: " + elem);
            if (elem != null) {
                String numeroEmpleado = elem.getAsString();
                // System.out.println("numeroEmpleado: " + numeroEmpleado);
                // String numeroEmpleado = elem.getAsString();
                JsonElement newElement = new JsonPrimitive(Integer.parseInt(numeroEmpleado));
                empleadoObj.add("numeroEmpleado", newElement);
            } else {
                JsonElement newElement = gson.toJsonTree("");
                empleadoObj.add("numeroEmpleado", newElement);
            }
            JsonArray conceptos = empleadoObj.getAsJsonArray("conceptos");

           /* long totalIncidencia = StreamSupport.stream(conceptos.spliterator(), false) // convierte JsonArray en
                                                                                        // Stream<JsonElement>
                    .map(JsonElement::getAsJsonObject)
                    .filter(concept -> {
                        String cveEst = concept.get("claveEstatal").getAsString();

                        return percepciones.stream()
                                .filter(p -> cveEst.equals(p.getCodigoEstatal()))
                                .findFirst() // buscamos la primera coincidencia
                                .filter(p -> !"TABULAR".equals(p.getTipo()) &&
                                        (p.getDescuentoTerceros() == null || !p.getDescuentoTerceros()) &&
                                        concept.get("monto").getAsDouble() != 0D)
                                .isPresent();
                    })
                    .count(); */

            long countByEmpleado=0;
            long countByEmpleadoAndPlaza=0;
            Boolean haveIncidences = false;


             countByEmpleadoAndPlaza = incidencias.stream()
                    .filter(mov -> mov.getEmpleado() != null && mov.getEmpleado().getIdNumeroEmpleado().equals(idEmpleado))
                    .filter(mov -> mov.getPlaza() != null && mov.getPlaza().getId().equals(idPlaza))
                    .count();

            if( countByEmpleadoAndPlaza == 0) {
                countByEmpleado = incidencias.stream()
                        .filter(mov -> mov.getEmpleado() != null && mov.getEmpleado().getIdNumeroEmpleado().equals(idEmpleado))
                        .count();
            }

            haveIncidences = countByEmpleadoAndPlaza>0 || countByEmpleado>0;

            Set<String> clavesActuales = conceptosToClaves(conceptos);

            List<JsonObject> faltantes = clavesOrdenadas.stream()
                    .filter(cve -> !clavesActuales.contains(cve))
                    .map(cve -> crearConceptoCero(titulosMap.get(cve)))
                    .toList();

            faltantes.forEach(conceptos::add);

            empleadoObj.add("incidencias", new JsonPrimitive(haveIncidences));

            empleadoObj.add("conceptos", ordenarPorClaveEstatal(conceptos));

            List<NotaEntity> notasEmpleado = notas.stream().filter(n -> n.getIdNumeroEmpleado().equals(idEmpleado))
                    .toList();
            Optional<NominaMotorChequeEntity> chequeOptional = cheques.stream()
                    .filter(c -> c.getJobEmpleado() != null && c.getJobEmpleado().getId().equals(id)
                            && c.getStatus() == ChequeStatus.ASIGNADO)
                    .findFirst();
            if (chequeOptional.isPresent()) {
                empleadoObj.add("cheque", new JsonPrimitive(chequeOptional.get().getNumeroCheque()));
            } else {
                empleadoObj.add("cheque", JsonNull.INSTANCE);
            }

            JsonArray notasArray = gson.toJsonTree(notasEmpleado).getAsJsonArray();

            empleadoObj.add("notas-correccion-pagos", notasArray);

        });

        JsonArray titulosOrdenados = ordenarPorClaveEstatal(new JsonArray());
        clavesOrdenadas.forEach(cve -> titulosOrdenados.add(titulosMap.get(cve)));

        JsonObject respuesta = new JsonObject();

        JsonObject jobStatus = gson.toJsonTree(jobStatusDTO).getAsJsonObject();

        respuesta.add("job-status", jobStatus);
        respuesta.add("titulos", titulosOrdenados);
        respuesta.add("empleados", empleadosJson);

        return respuesta;
    }

    /*
     * private Map<String, JsonObject> construirMapaTitulos(JsonArray empleadosJson)
     * {
     * Map<String, JsonObject> titulos = new HashMap<>();
     * 
     * empleadosJson.forEach(emp -> {
     * JsonArray conceptos = emp.getAsJsonObject().getAsJsonArray("conceptos");
     * conceptos.forEach(con -> {
     * JsonObject obj = con.getAsJsonObject();
     * String clave = obj.get("claveEstatal").getAsString();
     * titulos.computeIfAbsent(clave, k -> {
     * JsonObject nuevo = new JsonObject();
     * nuevo.addProperty("tipoConcepto", obj.get("tipoConcepto").getAsString());
     * nuevo.addProperty("claveEstatal", clave);
     * nuevo.addProperty("descripcion", obj.get("descripcion").getAsString());
     * return nuevo;
     * });
     * });
     * });
     * 
     * return titulos;
     * }
     */

    private Map<String, JsonObject> construirMapaTitulos__02(JsonArray empleadosJson) {
        Map<String, JsonObject> titulos = new HashMap<>();

        empleadosJson.forEach(emp -> {
            JsonArray conceptos = emp.getAsJsonObject().getAsJsonArray("conceptos");
            boolean sameEmployed = false;
            Map<String, Integer> titulosXEmp = new HashMap<>();

            conceptos.forEach(con -> {
                JsonObject obj = con.getAsJsonObject();
                String clave = obj.get("claveEstatal").getAsString();

                List<MotorNominaPercepcionEntity> percep = percepciones.stream()
                        .filter(p -> p.getCodigoEstatal() != null && p.getCodigoEstatal().equals(clave)).toList();
                obj.addProperty("idConcepto", percep.get(0).getId());

                JsonObject jo = titulos.get(clave);
                Integer joEmp = titulosXEmp.get(clave);

                if (joEmp == null) {
                    joEmp = 1;
                } else {
                    joEmp++;
                }
                titulosXEmp.put(clave, joEmp);

                if (jo == null) {
                    JsonObject nuevo = new JsonObject();

                    List<MotorNominaPercepcionEntity> per = percepciones.stream()
                            .filter(p -> p.getCodigoEstatal() != null && p.getCodigoEstatal().equals(clave)).toList();

                    nuevo.addProperty("idConcepto", per.get(0).getId());
                    nuevo.addProperty("tipoConcepto", obj.get("tipoConcepto").getAsString());
                    nuevo.addProperty("claveEstatal", clave);
                    nuevo.addProperty("tipo", per.get(0).getTipo());
                    nuevo.addProperty("descripcion", obj.get("descripcion").getAsString());
                    nuevo.addProperty("count", 1);
                    titulos.put(clave, nuevo);
                }
            });

            for (Map.Entry<String, Integer> entry : titulosXEmp.entrySet()) {
                // System.out.println("clave=" + entry.getKey() + ", valor=" +
                // entry.getValue());
                if (entry.getValue() > 1) {
                    JsonObject jobj = titulos.get(entry.getKey());

                    if (jobj.get("count").getAsInt() < entry.getValue()) {
                        jobj.addProperty("count", entry.getValue());
                        titulos.remove(entry.getKey());
                        titulos.put(entry.getKey(), jobj);
                    }

                }
            }

        });

        return titulos;
    }

    private Set<String> conceptosToClaves(JsonArray conceptos) {
        return StreamSupport.stream(conceptos.spliterator(), false)
                .map(e -> e.getAsJsonObject().get("claveEstatal").getAsString())
                .collect(Collectors.toSet());
    }

    private JsonObject crearConceptoCero(JsonObject base) {
        JsonObject nuevo = new JsonObject();

        String clave = base.get("claveEstatal").getAsString();

        List<MotorNominaPercepcionEntity> per = percepciones.stream()
                .filter(p -> p.getCodigoEstatal() != null && p.getCodigoEstatal().equals(clave)).toList();

        nuevo.addProperty("tipoConcepto", base.get("tipoConcepto").getAsString());
        nuevo.addProperty("claveEstatal", clave);
        nuevo.addProperty("tipo", per.get(0).getTipo());
        nuevo.addProperty("descripcion", base.get("descripcion").getAsString());
        nuevo.addProperty("monto", 0.0);
        return nuevo;
    }

    private JsonArray ordenarPorClaveEstatal(JsonArray array) {
        List<JsonObject> lista = StreamSupport.stream(array.spliterator(), false)
                .map(JsonElement::getAsJsonObject)
                .sorted(Comparator.comparing(o -> o.get("claveEstatal").getAsString()))
                .toList();

        JsonArray ordenado = new JsonArray();
        lista.forEach(ordenado::add);
        return ordenado;
    }
}

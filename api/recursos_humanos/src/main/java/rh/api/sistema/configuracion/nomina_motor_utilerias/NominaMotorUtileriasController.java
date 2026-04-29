package rh.api.sistema.configuracion.nomina_motor_utilerias;


import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.FiltrosBusquedaRequest;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.*;
import rh.core.persistence.model.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;


@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/nomina-motor-utilerias")
@Tag(name = "Nomina utilerias")
@Slf4j
public class NominaMotorUtileriasController {
    
    @Autowired
    private NominaMotorUtileriasService nominaMotorUtileriasService;

    @Autowired
    private CargaTabuladorBatchService batchService;

    @PostMapping("/pdfReportePreNomina")
    @Operation(summary = "Operaci\u00f3n para generar pdf de Reporte de la PreNomina")
    public ResponseEntity<?> pdfPreNomina(@RequestBody FiltrosBusquedaRequest request,
            @PageableDefault(size = 20, page = 0) Pageable pageable) {

        return  nominaMotorUtileriasService.generaPDFPreNomina(request, pageable);
    }

    @GetMapping("/poblarHabilitadoCCT")
    @Operation(summary = "Operaci\u00f3n para poblar el campo habilitado de Centro de Trabajo")
    public ResponseEntity<?> poblarHabiltiadoCCT(){

         nominaMotorUtileriasService.poblarHbilitadoCCT();
               
        return ResponseEntity.ok().body("Proceso Ejecutado.");
    }

    @GetMapping("/actualizaDatosBuroFile/{id}")
    @Operation(summary = "Operaci\u00f3n para actualizar datos del archivo buro file")
    public ResponseEntity<?> updateDatosXLSX(@PathVariable("id")  final String id){

        if(id!=null && id.equals("00")){
             nominaMotorUtileriasService.updateProyProgram();
        } else { 
            nominaMotorUtileriasService.updateProyProgram(id);
        }
               
        return ResponseEntity.ok().body("Proceso Ejecutado updateProyProgram.");
    }

    @GetMapping("/actualizarTipoNomBuroFile/{id}")
    @Operation(summary = "Operaci\u00f3n para actualizar los empleados plazas por medio del archivo buro file")
    public ResponseEntity<?> updateTipoNomsXLSX(@PathVariable("id")  final String id){

         nominaMotorUtileriasService.processUpdateTipoNom(id);
               
        return ResponseEntity.ok().body("Proceso Ejecutado TipoNomina.");
    }


    @GetMapping("/actualizarEmpleadosBuroFile/{id}")
    @Operation(summary = "Operaci\u00f3n para actualizar los empleados plazas por medio del archivo buro file")
    public ResponseEntity<?> updateEmpleadosXLSX(@PathVariable("id")  final String id){

         nominaMotorUtileriasService.processUpdateEmpleadosPlazas(id);
               
        return ResponseEntity.ok().body("Proceso Ejecutado Empleados.");
    }


    @GetMapping("/poblarFechasEmpleado")
    @Operation(summary = "Operaci\u00f3n para poblar fechas de los empleados")
    public ResponseEntity<?> updateFechasEmpleado(){

         nominaMotorUtileriasService.processFechasNominaEmpleados(); // processFaltantesEnBaseEmpleados (); //processFechasNominaEmpleados2();
               
        return ResponseEntity.ok().body("Proceso Ejecutado Empleados.");
    }

    @GetMapping("/poblarFechasEmpleadoPlaza")
    @Operation(summary = "Operaci\u00f3n para poblar fechas de la tabla empleado plaza")
    public ResponseEntity<?> updateFechasEmpleadoPlaza(){

         nominaMotorUtileriasService.processFechasEmpleadoPlaza();  
               
        return ResponseEntity.ok().body("Proceso Ejecutado Empleados Plaza.");
    }

    @PostMapping("/pdfJustificante")
    @Operation(summary = "Operaci\u00f3n para generar pdf de Justificante")
    public ResponseEntity<?> pdfJustificante(@RequestBody DatosRequestJustificante request){


               
        return  nominaMotorUtileriasService.generaPDFJustificante( request );
    }

    @GetMapping("/poblarUnificacionPlazas")
    @Operation(summary = "Operaci\u00f3n unificar las Plazas en Capital Humano")
    public ResponseEntity<?> poblarUnificacionPlazas(){

         nominaMotorUtileriasService.poblarUnificacionPlazas();
               
        return ResponseEntity.ok().body("Proceso Ejecutado para poblar Capital Humano.");
    }

    @GetMapping("/poblarTipoNomEmpleado")
    @Operation(summary = "Operaci\u00f3n para tipo de nomina de los empleados")
    public ResponseEntity<?> updateTipoNomEmpleado(){

         nominaMotorUtileriasService.processUpdateTipoNom();
               
        return ResponseEntity.ok().body("Proceso Ejecutado Empleados.");
    }

    @GetMapping("/poblarNumeroEmpleado")
    @Operation(summary = "Operaci\u00f3n para obtener numero de los empleados")
    public ResponseEntity<?> updateNumEmpleado(){

         nominaMotorUtileriasService.processUpdateNumEmpleado();
               
        return ResponseEntity.ok().body("Proceso Ejecutado Empleados.");
    }


    @GetMapping("/poblarDivisionPlazas")
    @Operation(summary = "Operaci\u00f3n para obtener datos dela division de plazas")
    public ResponseEntity<?> divisionPlazasXsl(){

         nominaMotorUtileriasService.processDivisionPlazas();
               
        return ResponseEntity.ok().body("Proceso Ejecutado.");
    }

    @GetMapping("/bancosEmpleadosXSL")
    @Operation(summary = "Operaci\u00f3n para obtener datos de bancos por Empleados")
    public ResponseEntity<List<TEFiliacionEntity>> bancoEmpleadosXsl(){

        List<TEFiliacionEntity> datosEmpleados = nominaMotorUtileriasService.bancoTeFiliacionProcess();
       
        if (datosEmpleados.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(datosEmpleados);
    }


    @GetMapping("/obtenerEmpleadosXSL")
    @Operation(summary = "Operaci\u00f3n para obtener datos Empleados a insertar")
    public ResponseEntity<List<TEFiliacionEntity>> listarEmpleadosXsl(){

        List<TEFiliacionEntity> datosEmpleados = 
        nominaMotorUtileriasService.descriptionTeFiliacionProcess();
        System.out.println(datosEmpleados.size());
        if (datosEmpleados.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(datosEmpleados);
    }

    @GetMapping("/obtenerPersonas")
    @Operation(summary = "Operaci\u00f3n para Personas a insertar")
    public ResponseEntity<List<PersonaEntity>> listaPersonas(){

        List<PersonaEntity> datosPersonas =  nominaMotorUtileriasService.personasProcessToTeFiliacion();
        System.out.println(datosPersonas.size());
        if (datosPersonas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(datosPersonas);
    }


    @GetMapping("/registrarEmpleados")
    @Operation(summary = "Operaci\u00f3n insertar empleados")
    public ResponseEntity<List<EmpleadoEntity>> listaEmpleados(){

        List<EmpleadoEntity> datosEmpleados =  nominaMotorUtileriasService.empleadosProcessFiliacionPersona();
        System.out.println(datosEmpleados.size());
        if (datosEmpleados.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(datosEmpleados);
    }

    @GetMapping("/registrarCentrosTrabajo")
    @Operation(summary = "Operaci\u00f3n insertar Centros de Trabajo")
    public ResponseEntity<List<MotorNominaCentroTrabajoEntity>> listaCentrosTrabajo(){

        List<MotorNominaCentroTrabajoEntity> datosCentrosTrabajo =  nominaMotorUtileriasService.poblarCentrosTrabajo();
        System.out.println(datosCentrosTrabajo.size());
        if (datosCentrosTrabajo.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(datosCentrosTrabajo);
    }

    @GetMapping("/actualizarCentrosTrabajo")
    @Operation(summary = "Operaci\u00f3n update Centros de Trabajo")
    public ResponseEntity<List<MotorNominaCentroTrabajoEntity>> updateCentrosTrabajo(){

        List<MotorNominaCentroTrabajoEntity> datosCentrosTrabajo =  nominaMotorUtileriasService.updateCentrosTrabajo();
        System.out.println(datosCentrosTrabajo.size());
        if (datosCentrosTrabajo.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(datosCentrosTrabajo);
    }


    @GetMapping("/obtenerPlazasXSL")
    @Operation(summary = "Operaci\u00f3n para obtener datos Empleados a insertar")
    public ResponseEntity<List<NominaMotorEmpladoPlazaEntity>> plazasXsl(){

        List<NominaMotorEmpladoPlazaEntity> datosEmpleados =  nominaMotorUtileriasService.poblarPlazas();
        System.out.println(datosEmpleados.size());
        if (datosEmpleados.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(datosEmpleados);
    }

    
    @GetMapping("/cat-plazas")
    @Operation(summary = "Operaci\u00f3n consultar lista de plazas")
    public ResponseEntity<Page<DTOPlazasLista>> listaPlazas(Pageable pageable){
        Page<DTOPlazasLista> plazas =  nominaMotorUtileriasService.plazas(pageable);
        if (plazas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(plazas);
    }


    @GetMapping("/cat-plazas/{id}")
    @Operation(summary = "Operaci\u00f3n para obtener el datos de plaza por plaza")
    public ResponseEntity<NominaMotorPlazaEntity> obtenerDatosPorPlaza(@PathVariable("id")  final Long id) throws Exception {
        NominaMotorPlazaEntity plazaObtenida =  nominaMotorUtileriasService.obtenerDatosPorPlaza(id);
        if (plazaObtenida == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(plazaObtenida);
    }

    @GetMapping("/generarAdmin")
    @Operation(summary = "Operaci\u00f3n pgenerar user admin seciruty")
    public ResponseEntity<?> generarAdmin(){

        // nominaMotorUtileriasService.generarAdmin();
               
        return ResponseEntity.ok().body("Proceso Admin security.");
    }

    @GetMapping("/conceptos/tabulares")
    @Operation(summary = "Operaci\u00f3n para actualizar conceptos tabulares")
    public ResponseEntity.BodyBuilder actualizar_conceptos_tabulares() throws Exception {
       nominaMotorUtileriasService.procesaTabulador();

        return ResponseEntity.ok();
    }

    @PostMapping("/conceptos")
    public ResponseEntity<?> subirArchivoConceptos() throws IOException {
        nominaMotorUtileriasService.iniciarCargaConceptos();
        return ResponseEntity.ok(Map.of(
                "mensaje",   "Archivo recibido y se está procesando",
                "procesoId", ""
        ));
    }

    @PostMapping("/conceptos/tabulares/{tipoTabuladorId}")
    public ResponseEntity<?> subirArchivoBatch(@RequestParam("file") MultipartFile file, @PathVariable Integer tipoTabuladorId) throws IOException {
        String procesoId = batchService.iniciarCarga(file,tipoTabuladorId);
        return ResponseEntity.ok(Map.of(
                "mensaje",   "Archivo recibido y se está procesando",
                "procesoId", procesoId
        ));
    }

    @GetMapping("/conceptos/tabulares/{id}")
    public ResponseEntity<?> consultarEstado(@PathVariable String id) {
        if (batchService.estaEnProceso(id)) {
            return ResponseEntity.ok(Map.of("estado","procesando"));
        }
        RespuestaCargaTabulador resultado = batchService.obtenerResultado(id);
        if (resultado == null) {
            return ResponseEntity.status(404).body("No se encontró el proceso con ID: " + id);
        }
        return ResponseEntity.ok(resultado);
    }

   // @PostMapping("/tipo-tabulador")
    //@Operation(summary = "Dar de alta un tipo de tabulador")
    //@ResponseStatus(HttpStatus.CREATED)
    //public ResponseEntity<String> crearTipoTabulador(
      //      @RequestBody TipoTabuladorRequest request) {
      //  nominaMotorUtileriasService.crearTipoTabulador(request);
        //return ResponseEntity
          //      .status(HttpStatus.CREATED)
            //    .body("Tipo de tabulador creado exitosamente");
    //}

   // @GetMapping("/tipo-tabulador")
   // @Operation(summary = "Listar todos los tipos de tabulador")
   // public ResponseEntity<List<NominaMotorTipoTabuladorEntity>> listarTiposTabulador() {
     //   List<NominaMotorTipoTabuladorEntity> tipos =
       //         nominaMotorUtileriasService.listarTiposTabulador();

        //if (tipos.isEmpty()) {
          //  return ResponseEntity.noContent().build();
        //}
        //return ResponseEntity.ok(tipos);
    //}

    @GetMapping("/tipo-tabulador/{id}/detalle")
    @Operation(summary = "Obtener un tipo de tabulador por ID y sus filas asociadas")
    public ResponseEntity<Map<String,Object>> obtenerPorIdConDetalle(
            @PathVariable Integer id) {
        try {
            Map<String,Object> resultado =
                    nominaMotorUtileriasService.obtenerTipoYDetalle(id);
            return ResponseEntity.ok(Map.of(
                    "message", "Datos de tipo y detalle obtenidos exitosamente",
                    "data",    resultado
            ));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

   // @Operation(summary = "Obtener filas de tabulador por tipo de nómina")
   // @GetMapping("/tabulador/tipo-nomina/{tipoNominaId}")
   // public ResponseEntity<?> obtenerTabuladorPorTipoNomina(
     //       @PathVariable Integer tipoNominaId) {
       // try {
           // Map<String,Object> resultado =
         //           nominaMotorUtileriasService.obtenerPorTipoNomina(tipoNominaId);
            //return ResponseEntity.ok(Map.of(
              //      "message", "Datos obtenidos correctamente",
                //    "data",    resultado
            //));
      //  } catch (EntityNotFoundException ex) {
        //    return ResponseEntity.status(HttpStatus.NOT_FOUND)
          //          .body(Map.of("message", ex.getMessage()));
        //}
   // }

    @Operation(summary = "Actualizar un tipo de tabulador existente")
    @PutMapping("/tipo-tabulador/{id}")
    public ResponseEntity<?> actualizarTipoTabulador(
            @PathVariable Integer id,
            @RequestBody TipoTabuladorRequest request) {
        try {
            NominaMotorTipoTabuladorEntity actualizado =
                    nominaMotorUtileriasService.actualizarTipoTabulador(id, request);
            return ResponseEntity.ok(Map.of(
                    "message", "Tipo de tabulador actualizado exitosamente",
                    "data",    actualizado
            ));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @Operation(summary = "Eliminar un tipo de tabulador por ID")
    @DeleteMapping("/tipo-tabulador/{id}")
    public ResponseEntity<?> eliminarTipoTabulador(@PathVariable Integer id) {
        try {
            nominaMotorUtileriasService.eliminarTipoTabulador(id);
            return ResponseEntity.ok(Map.of(
                    "message", "Tipo de tabulador eliminado exitosamente"
            ));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @Operation(summary = "Eliminar un registro de tabulador por ID")
    @DeleteMapping("/tabulador/{id}")
    public ResponseEntity<?> eliminarRegistroTabulador(@PathVariable Integer id) {
        try {
            nominaMotorUtileriasService.eliminarRegistroTabulador(id);
            return ResponseEntity.ok(Map.of(
                    "message", "Registro de tabulador eliminado exitosamente"
            ));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @PutMapping("/{id}/ammount")
    public ResponseEntity<?> updateAmmount(@PathVariable Integer id,
                                           @RequestBody AmmountUpdateRequest req) {
        if (req == null || req.ammount() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "ammount es requerido"));
        }
        nominaMotorUtileriasService.updateAmmount(id, req.ammount());
        return ResponseEntity.ok(Map.of(
                "message", "Actualizado",
                "id", id,
                "ammount", req.ammount()
        ));
    }

   // @PostMapping(path = "/tipo-tabulador/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
   // public ResponseEntity<?> crearYProcesar(
     //       @RequestPart("payload") String payloadJson,
       //     @RequestPart("file") MultipartFile file
    //) throws IOException {

      //  ObjectMapper mapper = new ObjectMapper();
      //  mapper.registerModule(new JavaTimeModule());
      //  TipoTabuladorRequest payload = mapper.readValue(payloadJson, TipoTabuladorRequest.class);

      //  NominaMotorTipoTabuladorEntity tipo = nominaMotorUtileriasService.crearTipoTabulador(payload);
      //  Integer tipoTabuladorId = tipo.getId();

       // String procesoId = batchService.iniciarCarga(file, tipoTabuladorId);

       // return ResponseEntity.ok(Map.of(
         //       "mensaje", "Tipo creado y archivo recibido; procesamiento en curso",
           //     "tipoTabuladorId", tipoTabuladorId,
             //   "procesoId", procesoId
       // ));
    //}

}

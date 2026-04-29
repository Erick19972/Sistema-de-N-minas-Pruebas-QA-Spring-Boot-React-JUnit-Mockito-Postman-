package rh.api.sistema.configuracion.filiacion;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.core.persistence.model.TEFiliacionEntity;

/**
 * Controlador para gestionar la filiación de empleados.
 * Proporciona endpoints para registrar, actualizar y obtener información de
 * filiación,
 * así como la gestión de documentos relacionados con el proceso.
 */
@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/filiacion")
@Tag(name = "Filiacion") // Etiqueta para documentación en Swagger
@Slf4j // Permite el uso de logs dentro de la clase
public class FiliacionController {

    @Autowired
    private FiliacionService filiacionService; // Servicio de filiación que maneja la lógica de negocio

    /**
     * Obtiene la información de filiación de un empleado a partir de su ID.
     *
     * @param id Identificador único de la filiación.
     * @return ResponseEntity con la información de la filiación.
     * @throws Exception en caso de error en la consulta.
     */
    @GetMapping("/obtenerFiliacionPorId/{id}")
    @Operation(summary = "Operación para obtener la filiación por ID")
    public ResponseEntity<?> obtenerFiliacionPorId(@PathVariable final Integer id) throws Exception {
        return filiacionService.obtenerFiliacionPorId(id);
    }


    /** /filiacion  En las rutas o URIS jamas poner verbos*/
    @PutMapping
    @Operation(summary = "Actualizar una filiación (el RFC se envía en el body)")
    public ResponseEntity<?> actualizarFiliacion(@RequestBody TEFiliacionEntity filiacion) {
        return filiacionService.putFiliacionPorRFC(filiacion);
    }

    /**
     * Guarda una nueva filiación junto con los datos del empleado.
     *
     * @param request Objeto que contiene la información de filiación del empleado.
     * @return FiliacionEmpleado con los datos guardados.
     * @throws Exception en caso de error en la operación.
     */
    @PostMapping("/guardarFiliacionEmpleado")
    @Operation(summary = "Operación para guardar una filiación y un empleado")
    public FiliacionEmpleado guardarFiliacionEmpleado(@RequestBody FiliacionEmpleado request) throws Exception {
        return filiacionService.guardarFiliacionEmpleado(request);
    }

    /**
     * Obtiene la información de filiación de un empleado a partir de su RFC.
     *
     * @param rfc Registro Federal de Contribuyentes del empleado.
     * @return ResponseEntity con la información de filiación.
     */
    @GetMapping("/obtenerPorRFC/{rfc}")
    @Operation(summary = "Operación para obtener la Filiación por RFC")
    public ResponseEntity<?> obtenerTEFiliacionPorRFC(@PathVariable final String rfc) {
        return filiacionService.obtenerTEFiliacionPorRFC(rfc);
    }

    /**
     * Guarda una filiación a partir de la información proporcionada en la entidad
     * TEFiliacionEntity.
     *
     * @param filiacion Objeto TEFiliacionEntity con la información de filiación.
     * @return ResponseEntity con la entidad guardada.
     * @throws Exception en caso de error en la operación.
     */
    @PostMapping("/guardarPorRFC")
    @Operation(summary = "Operación para guardar la Filiación por RFC")
    public ResponseEntity<?> guardarTEFiliacion(@RequestBody TEFiliacionEntity filiacion) {
        return filiacionService.guardarTEFiliacionPorRFC(filiacion);
    }

    /**
     *
     * @param rfc
     * @return
     */
    @GetMapping("/getPlantillaFiliacionByRFC/{rfc}")
    @Operation(summary = "Obtener Plantilla filiacion por rfc")
    public ResponseEntity<?> getPlantillaFiliacionByRFC(@PathVariable String rfc) {
        return filiacionService.getPlantillaFiliacionByRFC(rfc);
    }

    // @CrossOrigin(origins = "https://localhost:3000")
    // @GetMapping("/{rfc}")
    // @Operation(summary = "Obtiene todos los datos de la plantilla de filiación
    // por RFC")
    // public ResponseEntity<?> getDatosPlantillaFiliacion(@PathVariable String rfc)
    // {
    // try {
    // List<TEFiliacionEntity> datosPlantilla =
    // filiacionService.getDatosPlantillaFiliacion(rfc);
    // return ResponseEntity.ok(datosPlantilla);
    // } catch (Exception e) {
    // return ResponseEntity.internalServerError().body("Error al obtener la
    // plantilla de filiación.");
    // }
    // }

}

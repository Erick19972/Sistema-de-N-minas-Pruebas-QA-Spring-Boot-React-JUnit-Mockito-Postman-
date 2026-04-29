package rh.api.sistema.configuracion.nomina_motor_cheques;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.sistema.configuracion.nomina_motor_cheques.dto.AsignacionChequeRequest;
import rh.api.sistema.configuracion.nomina_motor_cheques.dto.CancelacionChequeRequest;
import rh.api.sistema.configuracion.nomina_motor_cheques.dto.ChequeResponseDTO;
import rh.api.sistema.configuracion.nomina_motor_cheques.dto.ReasignacionChequeRequest;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/cheques")
@Tag(name = "Gestión de Cheques", description = "APIs para la asignación, reasignación y cancelación de cheques de nómina")
public class NominaMotorChequesController {

        @Autowired
        private NominaMotorChequesService chequesService;

        @Operation(summary = "Buscar cheques por RFC o número de cheque")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Búsqueda exitosa"),
        })
        @GetMapping("/buscar")
        public ResponseEntity<List<ChequeResponseDTO>> getCheques(
                        @RequestParam(required = false) String rfc,
                        @RequestParam(required = false) String numeroCheque,
                        @RequestParam(required = false) Integer numeroQuincena) {

                List<ChequeResponseDTO> cheques = chequesService.getCheques(rfc, numeroCheque, numeroQuincena);
                return ResponseEntity.ok(cheques);
        }

        @Operation(summary = "Asignar un nuevo cheque a un pago de nómina")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Cheque asignado exitosamente"),
                        @ApiResponse(responseCode = "404", description = "JobStatus o Usuario no encontrado")
        })
        @PostMapping("/asignar")
        public ResponseEntity<ChequeResponseDTO> asignarCheque(@RequestBody AsignacionChequeRequest request) {
                ChequeResponseDTO chequeAsignado = chequesService.asignarCheque(request);
                return ResponseEntity.ok(chequeAsignado);
        }

        @Operation(summary = "Reasignar un cheque existente")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Cheque reasignado exitosamente"),
                        @ApiResponse(responseCode = "404", description = "Cheque original o Usuario no encontrado"),
                        @ApiResponse(responseCode = "409", description = "El cheque no se puede reasignar porque no está en estado ASIGNADO")
        })
        @PostMapping("/reasignar/{chequeId}")
        public ResponseEntity<ChequeResponseDTO> reasignarCheque(
                        @Parameter(description = "ID del cheque a reasignar") @PathVariable Long chequeId,
                        @RequestBody ReasignacionChequeRequest request) {
                ChequeResponseDTO nuevoCheque = chequesService.reasignarCheque(chequeId, request);
                return ResponseEntity.ok(nuevoCheque);
        }

        @Operation(summary = "Cancelar un cheque")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Cheque cancelado exitosamente"),
                        @ApiResponse(responseCode = "404", description = "Cheque o Usuario no encontrado"),
                        @ApiResponse(responseCode = "409", description = "El cheque ya ha sido cancelado previamente")
        })
        @PutMapping("/cancelar/{chequeId}")
        public ResponseEntity<ChequeResponseDTO> cancelarCheque(
                        @Parameter(description = "ID del cheque a cancelar") @PathVariable Long chequeId,
                        @RequestBody CancelacionChequeRequest request) {
                ChequeResponseDTO chequeCancelado = chequesService.cancelarCheque(chequeId, request);
                return ResponseEntity.ok(chequeCancelado);
        }
}
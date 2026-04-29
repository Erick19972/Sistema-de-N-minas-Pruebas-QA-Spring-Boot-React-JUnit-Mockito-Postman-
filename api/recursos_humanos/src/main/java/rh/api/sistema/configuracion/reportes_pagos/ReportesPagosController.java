package rh.api.sistema.configuracion.reportes_pagos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.reportes_pagos.dto.DatosRequestNoAdeudo;
import rh.api.sistema.configuracion.reportes_pagos.dto.DatosRequestPagoQuincena;
import rh.api.sistema.configuracion.reportes_pagos.dto.IngresoPorConcepto;
import rh.api.sistema.configuracion.reportes_pagos.dto.RegistrosPagoPlazas;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/reportes-pagos")
@Tag(name = "Reportes PDF de Pagos")
@Slf4j
public class ReportesPagosController {
 
    @Autowired
    private ReportesPagosService reportesPagosService;

    @PostMapping("/pdfNoAdeudoPago")
    @Operation(summary = "Operaci\u00f3n para generar pdf de reportes de pagos")
    public ResponseEntity<?> pdfNoAdeudo(@RequestBody DatosRequestNoAdeudo request){

        return  reportesPagosService.generaPDFNoAdeudoPagos( request );
    }

    @PostMapping("/pdfPagoQuincena")
    @Operation(summary = "Operaci\u00f3n para generar pdf de reportes de pago por quincena")
    public ResponseEntity<?> pdfPagoQuincena(@RequestBody DatosRequestPagoQuincena request){

        return  reportesPagosService.generaPDFPagoQuincena( request );
    }

    @PostMapping("/pdfPagoPeriodo")
    @Operation(summary = "Operaci\u00f3n para generar pdf de reportes de pago por periodo")
    public ResponseEntity<?> pdfPagoPeriodo(@RequestBody DatosRequestPagoQuincena request){

        return  reportesPagosService.generaPDFPagoPeriodo( request );
    }

    @PostMapping("/pdfPagoTotalPlaza")
    @Operation(summary = "Operaci\u00f3n para generar pdf de reportes de pago total plaza")
    public ResponseEntity<?> pdfPagoTotalPlaza(@RequestBody RegistrosPagoPlazas request){

        return  reportesPagosService.generaPDFPagoTotalPlaza( request );
    }

    @PostMapping("/pdfPagoIngresoConcepto")
    @Operation(summary = "Operaci\u00f3n para generar pdf de reportes de pago ingresos por concepto")
    public ResponseEntity<?> pdfPagoTotalPlaza(@RequestBody IngresoPorConcepto request){

        return  reportesPagosService.generaPDFPagoIngresoConcepto( request );
    }


}

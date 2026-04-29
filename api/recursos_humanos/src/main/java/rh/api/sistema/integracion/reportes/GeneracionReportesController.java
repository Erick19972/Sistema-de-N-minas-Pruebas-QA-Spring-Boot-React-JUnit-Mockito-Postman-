package rh.api.sistema.integracion.reportes;

import com.itextpdf.text.DocumentException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/reportes")
public class GeneracionReportesController {

    private final GeneracionReportesService reportesService;

    public GeneracionReportesController(GeneracionReportesService reportesService) {
        this.reportesService = reportesService;
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> descargarPdf() throws Exception {
        try {
            byte[] pdf = reportesService.generarReportePdf();
            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte.pdf")
                .body(pdf);
        } catch (DocumentException | IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(("Error generando PDF: " + e.getMessage()).getBytes());
        }
    }

    @GetMapping("/csv")
    public ResponseEntity<byte[]> descargarCsv() throws Exception {
        try {
            byte[] csv = reportesService.generarReporteCsv();
            return ResponseEntity.ok()
                .contentType(MediaType.valueOf("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte.csv")
                .body(csv);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(("Error generando CSV: " + e.getMessage()).getBytes());
        }
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> descargarExcel() throws Exception {
        try {
            byte[] excel = reportesService.generarReporteExcel();
            return ResponseEntity.ok()
                .contentType(MediaType.valueOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte.xlsx")
                .body(excel);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(("Error generando Excel: " + e.getMessage()).getBytes());
        }
    }

    @GetMapping("/txt")
    public ResponseEntity<byte[]> descargarTxt() {
        try {
            byte[] txt = reportesService.generarReporteTxt();
            return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte.txt")
                .body(txt);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(("Error generando TXT: " + e.getMessage()).getBytes());
        }
    }
}


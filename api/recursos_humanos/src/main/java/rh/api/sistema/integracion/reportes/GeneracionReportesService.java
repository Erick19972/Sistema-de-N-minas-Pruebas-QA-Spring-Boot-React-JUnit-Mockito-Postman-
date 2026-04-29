package rh.api.sistema.integracion.reportes;

import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.empleado.EmpleadoService;
import rh.api.sistema.configuracion.empleado.Empleado;
import rh.api.sistema.configuracion.empleado.MovimientoEmpleadoService;
import rh.api.sistema.configuracion.empleado.interfaces.MovimientoEmpleadoDTO;
import rh.core.persistence.model.EmpleadoEntity;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class GeneracionReportesService {

    private final EmpleadoService empleadoService;
    private final MovimientoEmpleadoService movimientoEmpleadoService;

    public GeneracionReportesService(EmpleadoService empleadoService,
                                     MovimientoEmpleadoService movimientoEmpleadoService) {
        this.empleadoService = empleadoService;
        this.movimientoEmpleadoService = movimientoEmpleadoService;
    }

    
    public byte[] generarReportePdf() throws Exception {
        List<EmpleadoEntity> empleados = new ArrayList<>(); // empleadoService.obtenerEmpleados(0, 10);

        List<MovimientoEmpleadoDTO> movimientos = movimientoEmpleadoService.obtenerMovimientos(null);


        Document document = new Document();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, baos);

        document.open();
        Font titulo = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
        document.add(new Paragraph("Reporte de Empleados y Movimientos", titulo));
        document.add(new Paragraph(" ")); 

    
        document.add(new Paragraph("=== Empleados ==="));
        for (EmpleadoEntity e : empleados) {
            document.add(new Paragraph(
                "ID: " + e.getIdNumeroEmpleado()
                + " | Cedula: " + e.getCedula()
                + " | CURP: " + e.getCURP()
                + " | Email: " + e.getEmail()
            ));
        }

        document.add(new Paragraph(" "));
        document.add(new Paragraph("=== Movimientos ==="));
        for (MovimientoEmpleadoDTO m : movimientos) {
            document.add(new Paragraph(
                "EmpleadoID: " + (m.getIdNumeroEmpleado() != null ? m.getIdNumeroEmpleado() : "N/A")
                + " | Tipo: " + (m.getIdTipoMovimiento() != null ? m.getIdTipoMovimiento() : "N/A")
                + " | Estado: " + (m.getEstado() != null ? m.getEstado() : "N/A")
            ));
        }        

        document.close();
        return baos.toByteArray();
    }

    public byte[] generarReporteCsv() throws Exception {
        List<EmpleadoEntity> empleados = new ArrayList<>(); // empleadoService.obtenerEmpleados();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter osw = new OutputStreamWriter(baos, "UTF-8");

        try (CSVPrinter csvPrinter = new CSVPrinter(osw, CSVFormat.DEFAULT
            .withHeader("idNumeroEmpleado", "Cedula", "CURP", "Email", "AnioEgreso"))) {
            for (EmpleadoEntity e : empleados) {
                csvPrinter.printRecord(
                    e.getIdNumeroEmpleado(),
                    e.getCedula(),
                    e.getCURP(),
                    e.getEmail(),
                    e.getAnioEgreso() != null 
                        ? e.getAnioEgreso().toString()
                        : ""
                );
            }
        }

        return baos.toByteArray();
    }

    public byte[] generarReporteExcel() throws Exception {
        List<EmpleadoEntity> empleados;
        empleados = new ArrayList<>(); // empleadoService.obtenerEmpleados();
        

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Empleados");

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Nombre");
        header.createCell(2).setCellValue("Primer Apellido");
        header.createCell(3).setCellValue("RFC");
        header.createCell(4).setCellValue("Fecha Ingreso");

        int rowIndex = 1;
        for (EmpleadoEntity e : empleados) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(e.getIdNumeroEmpleado());
            row.createCell(1).setCellValue(e.getCedula() != null ? e.getCedula() : "");
            row.createCell(2).setCellValue(e.getCURP() != null ? e.getCURP() : "");
            row.createCell(3).setCellValue(e.getEmail() != null ? e.getEmail() : "");
            row.createCell(4).setCellValue(
                e.getAnioEgreso() != null ? e.getAnioEgreso().toString() : ""
            );
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        wb.write(baos);
        wb.close();
        return baos.toByteArray();
    }

    public byte[] generarReporteTxt() throws Exception {
        List<EmpleadoEntity> empleados = new ArrayList<>(); //  empleadoService.obtenerEmpleados();

        StringBuilder sb = new StringBuilder();
        sb.append("REPORTE DE EMPLEADOS (TXT)\n");

        for (EmpleadoEntity e : empleados) {
            sb.append("ID: ").append(e.getIdNumeroEmpleado() != null ? e.getIdNumeroEmpleado().toString() : "N/A")
              .append(" | Cedula: ").append(e.getCedula() != null ? e.getCedula() : "N/A")
              .append(" | CURP: ").append(e.getCURP() != null ? e.getCURP() : "N/A")
              .append(" | Email: ").append(e.getEmail() != null ? e.getEmail() : "N/A")
              .append(" | AnioEgreso: ").append(e.getAnioEgreso() != null ? e.getAnioEgreso().toString() : "N/A")
              .append("\n");
        }
        
        return sb.toString().getBytes();
    }
}



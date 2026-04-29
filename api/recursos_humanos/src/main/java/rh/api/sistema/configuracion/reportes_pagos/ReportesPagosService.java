package rh.api.sistema.configuracion.reportes_pagos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.documentos.ImagenesSistemaService;
import rh.api.sistema.configuracion.documentos.DTOs.ImagenBase64ResponseDto;
import rh.api.sistema.configuracion.reportes_pagos.dto.ConceptoPagoQuincena;
import rh.api.sistema.configuracion.reportes_pagos.dto.DatosRequestNoAdeudo;
import rh.api.sistema.configuracion.reportes_pagos.dto.DatosRequestPagoQuincena;
import rh.api.sistema.configuracion.reportes_pagos.dto.IngresoPorConcepto;
import rh.api.sistema.configuracion.reportes_pagos.dto.RegistroPlaza;
import rh.api.sistema.configuracion.reportes_pagos.dto.RegistrosPagoPlazas;
import rh.core.utils.HtmlToPdfConverter;

@Service
@Slf4j
public class ReportesPagosService {

    @Value("${documentos.ruta-base}")
    private String BASE_STORAGE_PATH;

    @Autowired
    private ResourceLoader resourceLoader; // Inyección de ResourceLoader

    @Autowired
    private ImagenesSistemaService servicioImg;

    public ResponseEntity<?> generaPDFNoAdeudoPagos(DatosRequestNoAdeudo request) {
        try {
            String rutaDestino = BASE_STORAGE_PATH;
            String cuerpo = leerArchivoJustificante("constanciaNoAdeudo.html");

            // Fecha en letras
            String pattern = "dd/MM/yyyy";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
            String fechaHoy = simpleDateFormat.format(new Date());
            String fechaHoyStr = convertirFechaEnLetras(fechaHoy);

            // Logo centrado
            String htmlImage = "";
            try {
                ImagenBase64ResponseDto dto = servicioImg.obtenerImagenBase64(60); // 50 normal, 60 logo PAZ Zac
                String base64Image = dto.getBase64Image();
                htmlImage = "<img src=\"data:image/png;base64," + base64Image + "\" " +
                        "width=\"325\" height=\"auto\" alt=\"Logo\" " +
                        "style=\"position: absolute; top: -20pt; left: 50%; transform: translateX(-50%);\" ></img>";
            } catch (Exception ex) {
                log.error("Imagen no fue posible cargar ", ex);
            }

            // --- Reemplazos en plantilla
            cuerpo = cuerpo.replace("#IMAGEN_LOGO#", htmlImage);
            cuerpo = cuerpo.replace("#FECHA#", fechaHoyStr);

            // Null-safety helpers
            String filiacion = request.getFiliacion() != null ? request.getFiliacion() : "";
            String nombre = request.getNombre() != null ? request.getNombre() : "";
            String cct = request.getCct() != null ? request.getCct() : "";
            String motivo = request.getMotivo() != null ? request.getMotivo() : "";
            String region = request.getRegion() != null ? request.getRegion() : "";
            String integro = request.getIntegro() != null ? request.getIntegro() : "";

            // NUEVO: convenio → "Sí"/"No"
            String convenioTexto = Boolean.TRUE.equals(request.getConvenio()) ? "Sí" : "No";

            cuerpo = cuerpo.replace("#FILIACION#", filiacion);
            cuerpo = cuerpo.replace("#NOMBRE#", nombre);
            cuerpo = cuerpo.replace("#CENTROTRABAJO#", cct);
            cuerpo = cuerpo.replace("#MOTIVO#", motivo);
            cuerpo = cuerpo.replace("#REGION#", region);
            cuerpo = cuerpo.replace("#INTEGRO#", integro);

            // NUEVO: imprime el convenio en el PDF
            cuerpo = cuerpo.replace("#CONVENIO#", convenioTexto);

            // (Opcional) Persistir en BD que esta constancia se generó con convenio:
            // try {
            // ConstanciaNoAdeudo entidad = new ConstanciaNoAdeudo();
            // entidad.setFiliacion(filiacion);
            // entidad.setNombre(nombre);
            // entidad.setCct(cct);
            // entidad.setMotivo(motivo);
            // entidad.setRegion(region);
            // entidad.setIntegro(integro);
            // entidad.setConvenio(Boolean.TRUE.equals(request.getConvenio()));
            // entidad.setFechaGeneracion(LocalDateTime.now());
            // repositorioConstancias.save(entidad);
            // } catch (Exception ex) {
            // log.warn("No fue posible persistir la constancia en BD: {}",
            // ex.getMessage());
            // }

            // Generación y movimiento del PDF
            String nombreArchivo = filiacion + ".pdf";
            String pathTemporal = nombreArchivo; // genera en cwd
            HtmlToPdfConverter converter = new HtmlToPdfConverter();
            converter.converter(cuerpo, pathTemporal);

            Path carpeta = Paths.get(BASE_STORAGE_PATH, "documentos_temporales");
            Files.createDirectories(carpeta);
            Path destino = carpeta.resolve(nombreArchivo);
            Files.move(Path.of(pathTemporal), destino, StandardCopyOption.REPLACE_EXISTING);

            if (!Files.exists(destino)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("El archivo no existe en la ruta: " + destino.toString());
            }

            byte[] pdfBytes = Files.readAllBytes(destino);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + destino.getFileName() + "\"")
                    .body(pdfBytes);

        } catch (IOException e) {
            log.error("Error al leer/mover el archivo: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al leer el archivo.");
        } catch (Exception e) {
            log.error("Error al generar PDF para NoAdeudoPagos: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al generar PDF del NoAdeudoPagos: " + e.getMessage());
        }
    }

    public ResponseEntity<?> generaPDFPagoQuincena(DatosRequestPagoQuincena request) {

        try {

            String rutaDestino = BASE_STORAGE_PATH;
            String cuerpo = leerArchivoJustificante("PagoQuincenal_v2.html");

            String pattern = "dd/MM/yyyy";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
            String fechaHoy = simpleDateFormat.format(new Date());
            String fechaHoyStr = convertirFechaEnLetras(fechaHoy);

            String htmlImage = "";
            try {
                ImagenBase64ResponseDto dto = servicioImg.obtenerImagenBase64(50); // -- 50 logo normal -- 60 logo con
                                                                                   // lateral de año de la PAZ Zac
                String base64Image = dto.getBase64Image();
                // Generar la etiqueta HTML
                htmlImage = "<img class=\"header\" width=\"215\" height=\"79\" src=\"data:image/png;base64,"
                        + base64Image + "\"></img>";
            } catch (Exception ex) {
                log.error("Imagen no fue posible cargar ", ex);
            }

            cuerpo = cuerpo.replaceAll("#IMAGEN_LOGO#", htmlImage);

            // Inserta la fecha del documento convertida a texto.
            cuerpo = cuerpo.replaceAll("#FECHA#", fechaHoyStr);

            cuerpo = cuerpo.replaceAll("#RFC#", request.getRfc());
            cuerpo = cuerpo.replaceAll("#NOMBRE#", request.getNombre());
            cuerpo = cuerpo.replaceAll("#CHEQUE#", request.getCheque());
            cuerpo = cuerpo.replaceAll("#PLAZA#", request.getPlaza());

            cuerpo = cuerpo.replaceAll("#NIVEL#", request.getNivel());
            cuerpo = cuerpo.replaceAll("#CCT#", request.getCct());
            cuerpo = cuerpo.replaceAll("#UD#", request.getUd());
            cuerpo = cuerpo.replaceAll("#ESTATUS#", request.getEstatus());
            cuerpo = cuerpo.replaceAll("#QNAINI#", request.getQnaInicio());
            cuerpo = cuerpo.replaceAll("#QNAFIN#", request.getQnaFin());
            cuerpo = cuerpo.replaceAll("#QNAPROC#", request.getQnaProc());
            cuerpo = cuerpo.replaceAll("#CUENTA#", request.getCuenta());

            cuerpo = cuerpo.replaceAll("#PERCEPCIONES#", request.getPercepciones());
            cuerpo = cuerpo.replaceAll("#DEDUCCIONES#", request.getDeducciones());
            cuerpo = cuerpo.replaceAll("#LIQUIDO#", request.getLiquido());

            // Generar HTML para la tabla de movimientos
            String htmlMovimientos = generarHtmlMovimientos(request.getListPercepciones(),
                    request.getListDeducciones());

            // Sustituir el marcador del HTML
            cuerpo = cuerpo.replace("#CONTENIDO_CONCEPTOS#", htmlMovimientos);

            String nombreArchivo = request.getRfc() + ".pdf";
            // String pathCompleto = rutaDestino + "/" + nombreArchivo;
            String pathCompleto = nombreArchivo;
            HtmlToPdfConverter converter = new HtmlToPdfConverter();
            converter.converter(cuerpo, pathCompleto);

            String rutaDocumento = rutaDestino + "/" + nombreArchivo;

            Path carpeta = Paths.get(BASE_STORAGE_PATH,
                    "documentos_temporales");

            Files.createDirectories(carpeta);

            Path destino = carpeta.resolve(nombreArchivo);
            Files.move(Path.of(pathCompleto), destino, StandardCopyOption.REPLACE_EXISTING);

            if (rutaDocumento == null || rutaDocumento.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("La ruta del documento no está disponible para el ID: " + request.getRfc());
            }

            try {

                if (!Files.exists(destino)) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("El archivo no existe en la ruta: " + rutaDocumento);
                }

                byte[] pdfBytes = Files.readAllBytes(destino);

                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + destino.getFileName().toString() + "\"")
                        .body(pdfBytes);
            } catch (IOException e) {
                log.error("Error al leer el archivo: {}", e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error al leer el archivo.");
            }
        } catch (Exception e) {
            // Si ocurre cualquier excepción (lectura de HTML, conversión a PDF, acceso a
            // disco, etc.), se captura aquí.

            // Se registra un log de error detallado para debugging, incluyendo el
            // stacktrace completo.
            log.error("Error al generar PDF para PDFPagoQuincena: {}", e.getMessage(), e);

            // Se retorna una respuesta HTTP 500 con el mensaje de error al cliente o
            // consumidor del servicio.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al generar PDF del PDFPagoQuincena: " + e.getMessage());
        }
    }

    public ResponseEntity<?> generaPDFPagoPeriodo(DatosRequestPagoQuincena request) {

        try {

            String rutaDestino = BASE_STORAGE_PATH;
            String cuerpo = leerArchivoJustificante("PagoPeriodo.html");

            String pattern = "dd/MM/yyyy";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
            String fechaHoy = simpleDateFormat.format(new Date());
            String fechaHoyStr = convertirFechaEnLetras(fechaHoy);

            String htmlImage = "";
            try {
                ImagenBase64ResponseDto dto = servicioImg.obtenerImagenBase64(50); // -- 50 logo normal -- 60 logo con
                                                                                   // lateral de año de la PAZ Zac
                String base64Image = dto.getBase64Image();
                // Generar la etiqueta HTML
                htmlImage = "<img class=\"header\" width=\"215\" height=\"79\" src=\"data:image/png;base64,"
                        + base64Image + "\"></img>";
            } catch (Exception ex) {
                log.error("Imagen no fue posible cargar ", ex);
            }

            cuerpo = cuerpo.replaceAll("#IMAGEN_LOGO#", htmlImage);

            // Inserta la fecha del documento convertida a texto.
            cuerpo = cuerpo.replaceAll("#FECHA#", fechaHoyStr);

            cuerpo = cuerpo.replaceAll("#RFC#", request.getRfc());
            cuerpo = cuerpo.replaceAll("#NOMBRE#", request.getNombre());
            cuerpo = cuerpo.replaceAll("#CHEQUE#", request.getCheque());
            cuerpo = cuerpo.replaceAll("#PLAZA#", request.getPlaza());

            cuerpo = cuerpo.replaceAll("#NIVEL#", request.getNivel());
            cuerpo = cuerpo.replaceAll("#CCT#", request.getCct());

            cuerpo = cuerpo.replaceAll("#ESTATUS#", request.getEstatus());
            cuerpo = cuerpo.replaceAll("#QNAPAGO#", request.getQnaPago());
            cuerpo = cuerpo.replaceAll("#QNAPROC#", request.getQnaProc());

            cuerpo = cuerpo.replaceAll("#PERCEPCIONES#", request.getPercepciones());
            cuerpo = cuerpo.replaceAll("#DEDUCCIONES#", request.getDeducciones());
            cuerpo = cuerpo.replaceAll("#LIQUIDO#", request.getLiquido());

            // Generar HTML para la tabla de movimientos
            String htmlMovimientos = generarHtmlMovimientos(request.getListPercepciones(),
                    request.getListDeducciones());

            // Sustituir el marcador del HTML
            cuerpo = cuerpo.replace("#CONTENIDO_CONCEPTOS#", htmlMovimientos);

            String nombreArchivo = request.getRfc() + ".pdf";
            // String pathCompleto = rutaDestino + "/" + nombreArchivo;
            String pathCompleto = nombreArchivo;
            HtmlToPdfConverter converter = new HtmlToPdfConverter();
            converter.converter(cuerpo, pathCompleto);

            String rutaDocumento = rutaDestino + "/" + nombreArchivo;

            Path carpeta = Paths.get(BASE_STORAGE_PATH,
                    "documentos_temporales");

            Files.createDirectories(carpeta);

            Path destino = carpeta.resolve(nombreArchivo);
            Files.move(Path.of(pathCompleto), destino, StandardCopyOption.REPLACE_EXISTING);

            if (rutaDocumento == null || rutaDocumento.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("La ruta del documento no está disponible para el ID: " + request.getRfc());
            }

            try {

                if (!Files.exists(destino)) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("El archivo no existe en la ruta: " + rutaDocumento);
                }

                byte[] pdfBytes = Files.readAllBytes(destino);

                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + destino.getFileName().toString() + "\"")
                        .body(pdfBytes);
            } catch (IOException e) {
                log.error("Error al leer el archivo: {}", e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error al leer el archivo.");
            }
        } catch (Exception e) {
            // Si ocurre cualquier excepción (lectura de HTML, conversión a PDF, acceso a
            // disco, etc.), se captura aquí.

            // Se registra un log de error detallado para debugging, incluyendo el
            // stacktrace completo.
            log.error("Error al generar PDF para DFPagoPeriodo: {}", e.getMessage(), e);

            // Se retorna una respuesta HTTP 500 con el mensaje de error al cliente o
            // consumidor del servicio.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al generar PDF del DFPagoPeriodo: " + e.getMessage());
        }
    }

    public ResponseEntity<?> generaPDFPagoTotalPlaza(RegistrosPagoPlazas request) {

        try {

            String rutaDestino = BASE_STORAGE_PATH;
            String cuerpo = leerArchivoJustificante("PagoTotalPlaza.html");

            String pattern = "dd/MM/yyyy";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
            String fechaHoy = simpleDateFormat.format(new Date());
            String fechaHoyStr = convertirFechaEnLetras(fechaHoy);

            String htmlImage = "";
            try {
                ImagenBase64ResponseDto dto = servicioImg.obtenerImagenBase64(50); // -- 50 logo normal -- 60 logo con
                                                                                   // lateral de año de la PAZ Zac
                String base64Image = dto.getBase64Image();
                // Generar la etiqueta HTML
                htmlImage = "<img class=\"header\" width=\"215\" height=\"79\" src=\"data:image/png;base64,"
                        + base64Image + "\"></img>";
            } catch (Exception ex) {
                log.error("Imagen no fue posible cargar ", ex);
            }

            cuerpo = cuerpo.replaceAll("#IMAGEN_LOGO#", htmlImage);

            // Inserta la fecha del documento convertida a texto.
            cuerpo = cuerpo.replaceAll("#FECHA#", fechaHoyStr);

            cuerpo = cuerpo.replaceAll("#RFC#", request.getRfc());
            cuerpo = cuerpo.replaceAll("#NOMBRE#", request.getNombre());

            cuerpo = cuerpo.replaceAll("#PERCEPCIONES#", request.getPercepciones());
            cuerpo = cuerpo.replaceAll("#DEDUCCIONES#", request.getDeducciones());
            cuerpo = cuerpo.replaceAll("#LIQUIDO#", request.getLiquido());

            // Generar HTML para la tabla de Regsitros
            String htmlRegistros = generarHtmlRegsitros(request.getRegistros());

            // Sustituir el marcador del HTML
            cuerpo = cuerpo.replace("#CONTENIDO_REGISTROS#", htmlRegistros);

            String nombreArchivo = "TotalPlaza_" + request.getRfc() + ".pdf";
            // String pathCompleto = rutaDestino + "/" + nombreArchivo;
            String pathCompleto = nombreArchivo;
            HtmlToPdfConverter converter = new HtmlToPdfConverter();
            converter.converter(cuerpo, pathCompleto);

            String rutaDocumento = rutaDestino + "/" + nombreArchivo;

            Path carpeta = Paths.get(BASE_STORAGE_PATH,
                    "documentos_temporales");

            Files.createDirectories(carpeta);

            Path destino = carpeta.resolve(nombreArchivo);
            Files.move(Path.of(pathCompleto), destino, StandardCopyOption.REPLACE_EXISTING);

            if (rutaDocumento == null || rutaDocumento.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("La ruta del documento no está disponible para el ID: " + request.getRfc());
            }

            try {

                if (!Files.exists(destino)) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("El archivo no existe en la ruta: " + rutaDocumento);
                }

                byte[] pdfBytes = Files.readAllBytes(destino);

                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + destino.getFileName().toString() + "\"")
                        .body(pdfBytes);
            } catch (IOException e) {
                log.error("Error al leer el archivo: {}", e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error al leer el archivo.");
            }
        } catch (Exception e) {
            // Si ocurre cualquier excepción (lectura de HTML, conversión a PDF, acceso a
            // disco, etc.), se captura aquí.

            // Se registra un log de error detallado para debugging, incluyendo el
            // stacktrace completo.
            log.error("Error al generar PDF para PDFPagoTotalPlaza: {}", e.getMessage(), e);

            // Se retorna una respuesta HTTP 500 con el mensaje de error al cliente o
            // consumidor del servicio.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al generar PDF del PDFPagoTotalPlaza: " + e.getMessage());
        }
    }

    public ResponseEntity<?> generaPDFPagoIngresoConcepto(IngresoPorConcepto request) {
        try {

            String rutaDestino = BASE_STORAGE_PATH;
            String cuerpo = leerArchivoJustificante("IngresoPorConcepto.html");

            String pattern = "dd/MM/yyyy";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
            String fechaHoy = simpleDateFormat.format(new Date());
            String fechaHoyStr = convertirFechaEnLetras(fechaHoy);

            String htmlImage = "";
            try {
                ImagenBase64ResponseDto dto = servicioImg.obtenerImagenBase64(50); // -- 50 logo normal -- 60 logo con
                                                                                   // lateral de año de la PAZ Zac
                String base64Image = dto.getBase64Image();
                // Generar la etiqueta HTML
                htmlImage = "<img class=\"header\" width=\"215\" height=\"79\" src=\"data:image/png;base64,"
                        + base64Image + "\"></img>";
            } catch (Exception ex) {
                log.error("Imagen no fue posible cargar ", ex);
            }
            cuerpo = cuerpo.replaceAll("#IMAGEN_LOGO#", htmlImage);

            // Inserta la fecha del documento convertida a texto.
            cuerpo = cuerpo.replaceAll("#FECHA#", fechaHoyStr);

            cuerpo = cuerpo.replaceAll("#RFC#", request.getRfc());
            cuerpo = cuerpo.replaceAll("#NOMBRE#", request.getNombre());

            cuerpo = cuerpo.replaceAll("#TIPOCONCEPTO#", request.getTipoConcepto());
            cuerpo = cuerpo.replaceAll("#QNAINICIO#", request.getQnaInicio());
            cuerpo = cuerpo.replaceAll("#QNAFIN#", request.getQnaFin());
            cuerpo = cuerpo.replaceAll("#LIQUIDO#", request.getTotal());

            // Generar HTML para la tabla de Regsitros
            String htmlRegistros = generarHtmlRegsitrosConcepto(request.getRegistros());

            // Sustituir el marcador del HTML
            cuerpo = cuerpo.replace("#CONTENIDO_REGISTROS#", htmlRegistros);

            String nombreArchivo = "IngresoConcepto_" + request.getRfc() + ".pdf";
            // String pathCompleto = rutaDestino + "/" + nombreArchivo;
            String pathCompleto = nombreArchivo;
            HtmlToPdfConverter converter = new HtmlToPdfConverter();
            converter.converter(cuerpo, pathCompleto);

            String rutaDocumento = rutaDestino + "/" + nombreArchivo;

            Path carpeta = Paths.get(BASE_STORAGE_PATH,
                    "documentos_temporales");

            Files.createDirectories(carpeta);

            Path destino = carpeta.resolve(nombreArchivo);
            Files.move(Path.of(pathCompleto), destino, StandardCopyOption.REPLACE_EXISTING);

            if (rutaDocumento == null || rutaDocumento.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("La ruta del documento no está disponible para el ID: " + request.getRfc());
            }

            try {

                if (!Files.exists(destino)) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("El archivo no existe en la ruta: " + rutaDocumento);
                }

                byte[] pdfBytes = Files.readAllBytes(destino);

                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + destino.getFileName().toString() + "\"")
                        .body(pdfBytes);
            } catch (IOException e) {
                log.error("Error al leer el archivo: {}", e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error al leer el archivo.");
            }
        } catch (Exception e) {
            // Si ocurre cualquier excepción (lectura de HTML, conversión a PDF, acceso a
            // disco, etc.), se captura aquí.

            // Se registra un log de error detallado para debugging, incluyendo el
            // stacktrace completo.
            log.error("Error al generar PDF para IngresoPorConcepto: {}", e.getMessage(), e);

            // Se retorna una respuesta HTTP 500 con el mensaje de error al cliente o
            // consumidor del servicio.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al generar PDF del IngresoPorConcepto: " + e.getMessage());
        }
    }

    public String leerArchivoJustificante(String nombreFile) {
        Resource resource = resourceLoader.getResource("classpath:reportes/" + nombreFile);

        // resourceLoader.getResource("D:/Proyectos
        // FLOLOP/opt/justificanteSeduzac_v3.html");
        // resourceLoader.getResource("classpath:reportes/justificanteSeduzac_v3.html");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            StringBuilder contenido = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                contenido.append(linea).append("\n");
            }

            // Mostrar el contenido leído en consola para depuración
            System.out.println("========== INICIO DEL ARCHIVO reportes pagos.html ==========");
            // System.out.println(contenido.toString());
            System.out.println("=========== FIN DEL ARCHIVO reportes pagos.html =============");

            return contenido.toString();

        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo HTML", e);
        }
    }

    public String generarHtmlRegsitros(List<RegistroPlaza> listPlazas) {
        StringBuilder sb = new StringBuilder();

        if (!listPlazas.isEmpty()) {

            for (RegistroPlaza regi : listPlazas) {
                sb.append("<tr>");

                sb.append("<td  class=\"td1\" colspan=\"2\" style=\"vertical-align: top;\">").append(regi.getPlaza())
                        .append("</td>");
                sb.append("<td  class=\"td1\" style=\"vertical-align: top;\">").append(regi.getCct()).append("</td>");
                sb.append("<td  class=\"td1\" style=\"vertical-align: top;\">").append(regi.getNs()).append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;\">").append(regi.getCheque()).append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;\">").append(regi.getQnaInicio())
                        .append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;\">").append(regi.getQnaFin()).append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;\">").append(regi.getQnaProc())
                        .append("</td>");
                sb.append("<td class=\"td1\" colspan=\"2\" style=\"vertical-align: top;\">")
                        .append(regi.getEstadoPago()).append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;\">").append(regi.getPercepcion())
                        .append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;\">").append(regi.getDeduccion())
                        .append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;\">").append(regi.getLiquido())
                        .append("</td>");

                sb.append("</tr>\n");
            }

        }

        return sb.toString();
    }

    public String generarHtmlRegsitrosConcepto(List<RegistroPlaza> listPlazas) {
        StringBuilder sb = new StringBuilder();

        if (!listPlazas.isEmpty()) {
            int con = 1;
            for (RegistroPlaza regi : listPlazas) {
                sb.append("<tr>");

                sb.append("<td class=\"td1\" style=\"vertical-align: top; text-align: center;\">").append(con)
                        .append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;text-align: center;\">")
                        .append(regi.getPlaza()).append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;text-align: center;\">")
                        .append(regi.getCheque()).append("</td>");
                sb.append("<td class=\"td1\"  style=\"vertical-align: top;text-align: center;\">")
                        .append(regi.getQnaInicio()).append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;text-align: center;\">")
                        .append(regi.getQnaFin()).append("</td>");
                sb.append("<td class=\"td1\" style=\"vertical-align: top;text-align: center;\">")
                        .append(regi.getLiquido()).append("</td>");

                sb.append("</tr>\n");
            }

        }

        return sb.toString();
    }

    public String generarHtmlMovimientos(List<ConceptoPagoQuincena> listPercepciones,
            List<ConceptoPagoQuincena> listDeducciones) {
        StringBuilder sb = new StringBuilder();

        int cont = listPercepciones.size();
        if (listDeducciones.size() > cont) {
            cont = listDeducciones.size();
        }

        for (int i = 0; i < cont; i++) {
            sb.append("<tr>");
            // PERCEPCIONES
            if (!listPercepciones.isEmpty() && listPercepciones.size() > i) {
                ConceptoPagoQuincena m = listPercepciones.get(i);
                sb.append("<td style=\"vertical-align: top;\">").append(m.getCpto()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getDenominacion()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getDesde()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getHasta()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getImporte()).append("</td>");

            } else {
                sb.append("<td style=\"vertical-align: top;\"></td>");
                sb.append("<td style=\"vertical-align: top;\"></td>");
                sb.append("<td style=\"vertical-align: top;\"></td>");
                sb.append("<td style=\"vertical-align: top;\"></td>");
                sb.append("<td style=\"vertical-align: top;\"></td>");
            }
            // DEDUCCIONES
            if (!listDeducciones.isEmpty() && listDeducciones.size() > i) {
                ConceptoPagoQuincena m = listDeducciones.get(i);
                sb.append("<td style=\"vertical-align: top;\">").append(m.getCpto()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getDenominacion()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getDesde()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getHasta()).append("</td>");
                sb.append("<td style=\"vertical-align: top;\">").append(m.getImporte()).append("</td>");

            } else {
                sb.append("<td style=\"vertical-align: top;\"></td>");
                sb.append("<td style=\"vertical-align: top;\"></td>");
                sb.append("<td style=\"vertical-align: top;\"></td>");
                sb.append("<td style=\"vertical-align: top;\"></td>");
                sb.append("<td style=\"vertical-align: top;\"></td>");
            }

            sb.append("</tr>\n");

        }

        return sb.toString();
    }

    public String convertirFechaEnLetras(String fechaInicial) {
        try {

            DateTimeFormatter formatterEntrada = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            // Parseamos el String a LocalDate
            LocalDate fecha = LocalDate.parse(fechaInicial, formatterEntrada);

            // Formateador de salida con formato mexicano
            DateTimeFormatter formatterSalida = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy",
                    new Locale("es", "MX"));

            // Formateamos la fecha
            String fechaFormateada = fecha.format(formatterSalida);

            return fechaFormateada;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

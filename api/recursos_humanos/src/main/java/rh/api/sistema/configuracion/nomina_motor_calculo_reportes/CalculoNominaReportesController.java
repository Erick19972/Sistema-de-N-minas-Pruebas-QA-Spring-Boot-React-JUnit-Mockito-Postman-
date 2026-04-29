package rh.api.sistema.configuracion.nomina_motor_calculo_reportes;

import com.google.gson.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/nomina/totales/reportes")
public class CalculoNominaReportesController {

    @Autowired
    private CalculoNominaReportesService calculornominaReportesService;


    @GetMapping("/tabla-presentacion/job/{jobId}")
    public ResponseEntity<?> getListaTablaTotalCalculoNomina(@PathVariable String jobId) {

        JsonObject response = calculornominaReportesService.getListaTotalesCalculoNomina(jobId);
        try{

            ByteArrayOutputStream byteStream = new ByteArrayOutputStream();

            byte[] responseLength = response.toString().getBytes();
            int pesoEnKBAntes = responseLength.length/(1024*1024);

            System.out.println("Antes: "+pesoEnKBAntes);

            try (GZIPOutputStream gzipStream = new GZIPOutputStream(byteStream)) {
                gzipStream.write(response.toString().getBytes(StandardCharsets.UTF_8));
            } // <--- Al cerrar gzipStream se completa la compresión


            byte[] compressData = byteStream.toByteArray();

            HttpHeaders headers = new HttpHeaders();

            headers.add(HttpHeaders.CONTENT_ENCODING,"gzip");
            headers.add(HttpHeaders.CONTENT_TYPE,"application/json");

            int pesoEnKBDespues = compressData.length/(1024*1024);
            System.out.println("Despues: "+pesoEnKBDespues);
            return new ResponseEntity<>(compressData,headers, HttpStatus.OK);


        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        //return ResponseEntity.ok(response.toString());

    }

}

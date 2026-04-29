package rh.api.sistema.configuracion.pdf;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
public class PdfService {

    //private static final String RUTA_DOCUMENTOS = "static/documentos/documentos_filiacion/";
    private static final String RUTA_DOCUMENTOS = "/opt/SIAPSEZ/documentos/documentos_filiacion/";

    public Resource obtenerDocumento(String nombreArchivo) {
        try {
            //ClassPathResource recurso = new ClassPathResource(RUTA_DOCUMENTOS + nombreArchivo);

            File file = new File(RUTA_DOCUMENTOS + nombreArchivo);
            Resource recurso = new FileSystemResource(file);

            if (recurso.exists()) {
                return new InputStreamResource(recurso.getInputStream());
            } else {
                return null;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}

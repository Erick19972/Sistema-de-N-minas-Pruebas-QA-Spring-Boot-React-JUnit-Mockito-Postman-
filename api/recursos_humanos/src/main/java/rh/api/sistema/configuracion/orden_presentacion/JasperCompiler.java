package rh.api.sistema.configuracion.orden_presentacion;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class JasperCompiler {
    public static void main(String[] args) {
        try {
            // Obtener el archivo desde el classpath (donde está en target/classes/)
            InputStream jrxmlStream = JasperCompiler.class.getClassLoader()
                    .getResourceAsStream("reportes/OrdenPresentacionDocente.jrxml");

            if (jrxmlStream == null) {
                throw new RuntimeException("❌ No se encontró ReporteFiliacion3.jrxml en classpath (target/classes/reportes/)");
            }

            // Crear un archivo temporal para la compilación
            Path tempFile = Files.createTempFile("OrdenPresentacionDocente", ".jrxml");
            Files.copy(jrxmlStream, tempFile, StandardCopyOption.REPLACE_EXISTING);

            // Ruta donde se guardará el archivo compilado (.jasper)
            String jasperFilePath = "src/main/resources/reportes/OrdenPresentacionDocente.jasper";

            // Compilar el archivo JRXML a JASPER
            JasperCompileManager.compileReportToFile(tempFile.toString(), jasperFilePath);
            System.out.println("✅ Reporte compilado con éxito en: " + jasperFilePath);
        } catch (JRException e) {
            System.err.println("❌ Error al compilar el reporte: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Error inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
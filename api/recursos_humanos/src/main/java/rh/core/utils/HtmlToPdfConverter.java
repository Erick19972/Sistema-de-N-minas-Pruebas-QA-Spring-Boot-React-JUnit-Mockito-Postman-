package rh.core.utils;


import org.xhtmlrenderer.pdf.ITextRenderer;
import java.io.*;

public class HtmlToPdfConverter {
    

    public void converter(String htmlContent, String outputPdfPath) {
            try {

                // Convertir el archivo HTML a PDF
                convertHtmlToPdf(htmlContent, outputPdfPath);

                System.out.println("Archivo HTML convertido a PDF con éxito.");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private void convertHtmlToPdf(String htmlContent, String outputPdfPath) throws Exception {
            // Leer el contenido del archivo HTML
            //String htmlContent = readHtmlFile(inputHtmlPath);

            // Crear el renderizador de PDF
            ITextRenderer renderer = new ITextRenderer();

            // Configurar el contenido HTML en el renderizador
            renderer.setDocumentFromString(htmlContent);

            // Realizar el layout (organizar el contenido)
            renderer.layout();

            // Escribir el PDF en un archivo
            try (OutputStream outputStream = new FileOutputStream(outputPdfPath)) {
                renderer.createPDF(outputStream);
            }
        }

        private String readHtmlFile(String filePath) throws IOException {
            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
            }
            return content.toString();
        }
}

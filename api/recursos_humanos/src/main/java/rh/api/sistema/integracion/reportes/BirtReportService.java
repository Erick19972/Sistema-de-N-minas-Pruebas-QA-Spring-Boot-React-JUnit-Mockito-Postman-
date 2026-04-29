package rh.api.sistema.integracion.reportes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import rh.core.exception.ApiException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;

@Service
public class BirtReportService {
    @Value("${url.reportes-birt}")
    private String urlBirt;

    /**
     * Descargar desde una URL y devolver como cadena en Base64.
     *
     * @param reporte Reporte a descargar
     * @return Archivo descargado en formato Base64
     */
    public String downloadUrlToBase64(String reporte) {
        byte[] contentBytes = downloadUrlToByte(reporte);
        return encodeToBase64(contentBytes);
    }

    /**
     * Método para manejar la descarga desde la URL y devolver el contenido como array de bytes.
     *
     * @param reporte  Reporte a descargar
     * @return Contenido del archivo en formato de array de bytes
     */
    public byte[] downloadUrlToByte(String reporte) {
        try {
            String urlReportConnection = urlBirt + reporte;
            URL url = new URL(urlReportConnection);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestMethod("GET");

            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new ApiException("ERROR: No se pudo descargar el archivo. Código de respuesta HTTP: " + responseCode);
            }

            try (InputStream inputStream = httpURLConnection.getInputStream();
                 ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    byteArrayOutputStream.write(buffer, 0, bytesRead);
                }
                return byteArrayOutputStream.toByteArray();
            } finally {
                httpURLConnection.disconnect();
            }
        } catch (IOException e) {
            throw new ApiException("ERROR: " + e.getMessage(), e);
        }
    }

    /**
     * Método auxiliar para codificar un array de bytes en Base64.
     *
     * @param data Array de bytes a codificar
     * @return Cadena Base64
     */
    private String encodeToBase64(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }
}

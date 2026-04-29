package rh.api.sistema.configuracion.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class HmacUtil {

    /**
     * Genera la firma HMAC-SHA256 en Base64
     * @param stringToSign El texto plano que se quiere firmar
     * @param secretKey La clave secreta (Secret Key)
     * @return Firma en Base64
     */
    public static String generateSignature(String stringToSign, String secretKey) {
        try {
            // Algoritmo de firma
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes("UTF-8"), "HmacSHA256");
            sha256_HMAC.init(secretKeySpec);

            // Calcular el HMAC
            byte[] rawHmac = sha256_HMAC.doFinal(stringToSign.getBytes("UTF-8"));

            // Devolver en Base64
            return Base64.getEncoder().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("Error generando firma HMAC-SHA256", e);
        }
    }

    // Ejemplo de uso
    public static void main(String[] args) {
        String stringToSign = "POST\n*/*\napplication/json\nx-ca-key:22668945\n/artemis/api/resource/v1/person/personId/personInfo";
        String secretKey = "gN9NVaq8sOW8MUNrhWJ4";

        String signature = generateSignature(stringToSign, secretKey);
        System.out.println("Firma generada: " + signature);
    }
}

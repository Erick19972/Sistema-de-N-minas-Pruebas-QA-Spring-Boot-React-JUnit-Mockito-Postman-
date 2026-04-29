package rh.api.sistema.configuracion.reloj_checador.security;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

public class ArtemisSigner {

    public static String buildStringToSign(
            String httpMethod,
            String accept,
            String contentType,
            Map<String, String> xCaHeadersInOrder,
            String canonicalizedResource
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append(httpMethod).append("\n")
                .append(nz(accept)).append("\n")
                .append("")          .append("\n")
                .append(nz(contentType)).append("\n")
                .append("")          .append("\n");

        for (Map.Entry<String, String> e : xCaHeadersInOrder.entrySet()) {
            sb.append(e.getKey().toLowerCase()).append(":").append(e.getValue()).append("\n");
        }

        sb.append(canonicalizedResource);
        return sb.toString();
    }

    public static String canonicalizedResource(URI uri) {
        if (uri.getQuery() == null || uri.getQuery().isEmpty()) return uri.getPath();
        return uri.getPath() + "?" + uri.getQuery();
    }

    public static Map<String,String> orderedHeadersFromCsv(String csv, Map<String,String> valuesByKeyLowercase) {
        Map<String,String> out = new LinkedHashMap<>();
        String[] keys = csv.split(",");
        for (String key : keys) {
            String k = key.trim().toLowerCase();
            if (valuesByKeyLowercase.containsKey(k)) {
                out.put(k, valuesByKeyLowercase.get(k));
            }
        }
        return out;
    }

    private static String nz(String s) { return (s == null) ? "" : s; }
}

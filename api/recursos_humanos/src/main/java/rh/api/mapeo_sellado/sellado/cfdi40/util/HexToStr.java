
package rh.api.mapeo_sellado.sellado.cfdi40.util;

public class HexToStr {

    public static String convertir(String sHex) {
        String hex = sHex;
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }

        String multi = new String(bytes);
        return multi;
    }
}

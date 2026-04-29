package rh.core.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Validaciones {

    public static final String patronCurp = "[A-Z][AEIOUX][A-Z]{2}[0-9]{2}(0[1-9]|1[012])(0[1-9]|[12][0-9]|3[01])[MH]([ABCMTZ]S|[BCJMOT]C|[CNPST]L|[GNQ]T|[GQS]R|C[MH]|[MY]N|[DH]G|NE|VZ|DF|SP)[BCDFGHJ-NP-TV-Z]{3}[0-9A-Z][0-9]";

    public static boolean validaCURP(String curp) {
        return curp.toUpperCase().matches(patronCurp);
    }


    public static BigDecimal numeroDecimales(String cadena, int decMan, int round) {
        BigDecimal res = BigDecimal.ZERO;

        try {
            if (cadena.contains(",")) {
                cadena = cadena.replaceAll(",", "");
            }

            if (cadena.contains("$")) {
                cadena = cadena.replace("$", "");
            }
            if (cadena.contains("T")) {
                cadena = cadena.replaceAll("T", "");
            }
            if (cadena.contains("%")) {
                cadena = cadena.replaceAll("%", "");
            }

            cadena = eliminaEspaciosCadena(cadena);
            if (cadena != null && !cadena.equals("")) {
                if (round == 0) { //Sin redondeo 1=Truncar, 6=redondear
                    res = new BigDecimal(cadena).setScale(decMan, RoundingMode.DOWN);

                } else {
                    res = new BigDecimal(cadena).setScale(decMan, round);

                }
            }// END IF
        } catch (Exception e) {
            //log.error("numeroDecimales: " + cadena + " ", e);
        }
        return res;
    }

    private static String eliminaEspaciosCadena(String cadena) {
        String cadenaConEspacio = "";
        String[] dato = cadena.split("\\s+");
        cadena = "";
        for (int i = 0; i < dato.length; ++i) {
            cadena = cadena + dato[i];
        }
        cadenaConEspacio = cadena.trim();
        return cadenaConEspacio;
    }
    
}

package rh.api.sistema.configuracion.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Utilities {

    static public final String FECHA_SIEMPRE_VIGENTE = "2099-01-01";

    static private SimpleDateFormat parseador = new SimpleDateFormat("yyyy-MM-dd");

    static public Date getDateFromString( String fecha ){

        Date date = null;
        try {
            date = parseador.parse(fecha);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date;
    }


    static public Long getDiferenciaDiasEntreDosDate( Date desde, Date hasta ){

        long startTime = desde.getTime() ;
        long endTime = hasta.getTime();
        long diasDesde = (long) Math.floor(startTime / (1000*60*60*24)); // convertimos a dias, para que no afecten cambios de hora
        long diasHasta = (long) Math.floor(endTime / (1000*60*60*24)); // convertimos a dias, para que no afecten cambios de hora
        return diasHasta - diasDesde;


    }

    static public String getStringFromDate( Date date ){
        return parseador.format(date);
    }

    static public Integer getPeriodo( Date date ){

        String fecha = parseador.format(date);
        String res = "";

        if(fecha.equals(FECHA_SIEMPRE_VIGENTE)) {

            res = "999999";

        }else{

            String dd = fecha.split("-")[0];
            String mm = fecha.split("-")[1];
            String yyyy = fecha.split("-")[2];

            Integer qq = Integer.parseInt(mm) * 2;

            if (Integer.parseInt(dd) >= 1 && Integer.parseInt(dd) <= 15)
                qq -= 1;

            if (qq < 10)
                res = yyyy + "0" + qq;
            else
                res = yyyy + "" + qq;
        }

        return Integer.parseInt(res);

    }

    static public Date getFechaSiempreVigente() {
        return getDateFromString( FECHA_SIEMPRE_VIGENTE );
    }

}

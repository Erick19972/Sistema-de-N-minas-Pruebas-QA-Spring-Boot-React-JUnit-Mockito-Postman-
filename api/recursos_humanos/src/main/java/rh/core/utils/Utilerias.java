package rh.core.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;

public class Utilerias {
    
    public static void main(String[] args) {
      // int q =  calcularQuincena(LocalDate.of(2025,05 ,16));
        int q = 0;
        SimpleDateFormat myFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date fec = null;
        try {
            fec = myFormat.parse("2024-08-16");
            System.out.println(fec.getDate());
              q =  calcularQuincena(LocalDate.of(fec.getYear(),fec.getMonth()+1 ,fec.getDate()));
        } catch (ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
            System.out.println(":::: " + fec.getYear());
            System.out.println(Integer.parseInt(fec.getYear()+""+q ));
       

       System.out.println("Quincena "+q);
    }

    public static int calcularQuincena(LocalDate fecha) {
        int q = 1;
        int diaDelMes = fecha.getDayOfMonth(); // Obtiene el día del mes (1-31)
        System.out.println("diaDelMes: "+diaDelMes);

        int mes = fecha.getMonthValue();
        System.out.println(" Mes: "+fecha.getYear());
        if (diaDelMes <= 15) {
            q = 1; // Primera quincena
        } else {
            q =  2; // Segunda quincena
        }

        /*if( mes == 1 ){
            q = mes * q;
        } else { */
            if(q ==1 ){
                q = (mes * 2) -1;
            } else {
                q = mes *2;
            }
        //}

        return q;
    }
}

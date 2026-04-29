package rh.api.sistema.configuracion.capital_humano.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class DatosCapitalHumanoPlazaDTO {

    private Long plaza_id;
    private String clavePresupuestal;
    private String cvefed;
    private String cod;
    private String cons;
    private String horas;
    private String motivo;
    private String nivel_sueldo;
    private String unidad;
    private String subUnidad;
    private String numero;    
    private Long cve_fed_id;
    private String estatus;    



    public DatosCapitalHumanoPlazaDTO(Long plaza_id, String clavePresupuestal, String cvefed, String cod, String cons,
                                 String horas, String motivo, String unidad, String subUnidad,
                                 String nivel_sueldo, String numero,Long cve_fed_id,String estatus) {
        this.plaza_id = plaza_id;
        this.clavePresupuestal = clavePresupuestal;
        this.cvefed = cvefed;
        this.cod = cod;
        this.cons = cons;
        this.horas = horas;
        this.motivo = motivo;
        this.unidad = unidad;
        this.subUnidad = subUnidad;
        this.nivel_sueldo = nivel_sueldo;
        this.numero = numero;
        this.horas = horas;
        this.cve_fed_id = cve_fed_id;
    }

    public DatosCapitalHumanoPlazaDTO(Long plaza_id, String clavePresupuestal, String cvefed, Integer cod, String cons,
                                 Integer horas, String motivo, String unidad, String subUnidad,
                                 Integer nivel_sueldo, String numero,Long cve_fed_id,String estatus) {
        this.plaza_id = plaza_id;
        this.clavePresupuestal = clavePresupuestal;
        this.cvefed = cvefed;
        this.cod = cod.toString();
        this.cons = cons;
        this.horas = horas.toString();
        this.motivo = motivo;
        this.unidad = unidad;
        this.subUnidad = subUnidad;
        this.nivel_sueldo = nivel_sueldo.toString();
        this.numero = numero;
        this.horas = horas.toString();
        this.cve_fed_id = cve_fed_id;
         this.estatus = estatus;
    }



    public DatosCapitalHumanoPlazaDTO() {
        //TODO Auto-generated constructor stub
    }

}

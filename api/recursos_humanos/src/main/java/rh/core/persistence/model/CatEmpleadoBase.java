package rh.core.persistence.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CatEmpleadoBase {
   
    private String RFC;
    private String CURP;
    private String NOMBRE;
    private String AP_PATERNO;
    private String AP_MATERNO;
    private String centroTrabajo;
    private String nombreCct;
    private String tipoCct;
    private String regionCct;

    private String clavePresupuestal;
    private String plaza;
    private String horas;
    private String codigoPago;
    private String unidad;
    private String subUnidad;
    private String categoriPuesto;
    private String conPlaza;
    private String claveFederal;
    private String puesto;
    private String categoria;
    private String nivel;
    
    private String numeroEmpleado;
    private String tipoNomina;
    private String nss;

    private String genero;

    private String fechaSep;
    private String fechaAlta;
    private String fechaBaja;
    private String fechaQuinquenio;
    private String rfcAnterior;

    private String isttezac;

    private String clabe;
    private String banco;
    private String codigoPostal;


    private String objetivo;
    private String proyecto;
    private String programa;
    private String subPrograma;
    private String componente;
    private String actividad;
    private String unid;
 
}

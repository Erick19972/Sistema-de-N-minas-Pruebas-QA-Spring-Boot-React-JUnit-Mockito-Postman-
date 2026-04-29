package rh.api.sistema.configuracion.nomina_motor_cat_puestos.dtos;

//import lombok.AllArgsConstructor;
//import lombok.Data;

public interface DatosCatPuestosDTO {

    /*
    private Integer catPuestoId;
    private Integer puestoId;
    private Integer claveFederalId;
    private Integer categoriaId;
    private String cvefed;
    private String puestoName;
    private String categoriaName;
    */

    public Integer getCatPuestoId() ;
    public Integer getPuestoId()  ;
    public Integer getClaveFederalId() ;
    public Integer getCategoriaId() ;
    public String getCvefed() ;
    public String getPuestoName() ;
    public String getCategoriaName() ;

    public Integer getModeloId()  ;
    public String getModelo()  ;
    public String getSubModelo()  ;
    
}

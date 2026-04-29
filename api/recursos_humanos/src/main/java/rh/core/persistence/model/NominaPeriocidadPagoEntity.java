package rh.core.persistence.model;
 
 import java.util.Date;
 
 import com.fasterxml.jackson.annotation.JsonFormat;
 
 import jakarta.persistence.Column;
 import jakarta.persistence.Entity;
 import jakarta.persistence.GeneratedValue;
 import jakarta.persistence.GenerationType;
 import jakarta.persistence.Id;
 import jakarta.persistence.Table;
 import lombok.Data;
 
 @Data
 @Entity
 @Table(name = "cat_nomina_periodicidad_pago")
 public class NominaPeriocidadPagoEntity {
    
     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     @Column(name = "id")
     private Integer id;
 
     @Column(name = "clave")
     private String clave;
 
     @Column(name = "descripcion")
     private String descripcion;
 
     @Column(name = "c_periodicidad_pago ")
     private String periocidadPago;
     
     @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
     @Column(name = "fecha_inicio_vigencia ")
     private Date fechaInicioVigencia;
 
     @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
     @Column(name = "fecha_fin_vigencia ")
     private Date fechaFinVigencia;
 
     @Column(name = "estatus")
     private Integer estatus;
 }
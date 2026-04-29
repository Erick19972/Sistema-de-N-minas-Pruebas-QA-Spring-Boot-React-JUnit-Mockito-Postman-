package rh.api.sistema.configuracion.orden_presentacion;

import jakarta.persistence.*;

@Entity
@Table(name = "te_docs")
public class TeDocs {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rfc", nullable = false)
    private String rfc;

    @Column(name = "orden_presentacion")
    private String ordenPresentacion;

 // Getters y Setters
    public String getRfc() {return rfc;}
    public void setRfc(String rfc) {this.rfc = rfc;}
    
    public String getOrdenPresentacion() {return ordenPresentacion;}
    public void setOrdenPresentacion(String ordenPresentacion) {this.ordenPresentacion = ordenPresentacion;}
}
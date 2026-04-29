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
@Table(name = "cat_nomina_origen_recurso")
public class NominaOrigenRecursoEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "clave", unique = true, nullable = false, length = 10)
    private String clave;

    @Column(name = "c_origen_recurso", unique = true, nullable = false, length = 2)
    private String origenRecurso;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "estatus")
    private Integer estatus;
}

package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "dias_festivos")
public class DiasFestivosEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "fecha")
    private Date fecha;

    @Column(name = "fecha_fin")
    private Date fechaFin;

    @Column(name = "periodo")
    private Integer periodo;

    @Column(name = "colorHex")
    private String color;
}

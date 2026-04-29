package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "ProcesosAltas")
public class ProcesosAltasEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "Estatus")
    private Integer estatus;

    @Column(name = "FechaInicio")
    private LocalDate fechaInicio;

    @Column(name = "CCT")
    private String cct;

    @Column(name = "NombreCCT")
    private String nombreCCT;

    @Column(name = "Personal")
    private String personal;

    @Column(name = "ClavFed")
    private String clavFed;

    @Column(name = "Puesto")
    private String puesto;

    @Column(name = "CAT")
    private String cat;

    @Column(name = "Grado")
    private String grado;

    @Column(name = "Alumnado")
    private Integer alumnado;

    @Column(name = "RFC")
    private String rfc;
}

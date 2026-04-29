package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "incapacidades")
public class IncapacidadesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "empleado_titular_id")
    private Integer empleadoTitularId;

    @Column(name = "puesto_id")
    private Integer puestoId;

    @Column(name = "empleado_interino_id")
    private Integer empleadoInternoId;

    @Column(name = "puesto_interino_id")
    private Integer puestoInternoId;

    @Column(name = "clave_cct")
    private String claveCCT;

    @Column(name = "numero_serie_incapacidad")
    private String numeroSerieIncapacidad;

    @Column(name = "desde")
    private Date desde;

    @Column(name = "hasta")
    private Date hasta;

    @Column(name = "dias_incapacidad")
    private Integer diasIncapacidad;

    @Column(name = "status")
    private String status;

    @Column(name = "motivo")
    private String motivo;

    @Column(name = "sueldoDiario")
    private Double sueldoDiario;

    @Column(name = "puesto")
    private String puesto;

}

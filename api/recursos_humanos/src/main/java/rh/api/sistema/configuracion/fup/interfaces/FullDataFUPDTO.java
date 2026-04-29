package rh.api.sistema.configuracion.fup.interfaces;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import jakarta.persistence.Column;
import lombok.Data;
import rh.core.persistence.model.MovimientosFupEntity;
import rh.core.persistence.model.RecursoFupEntity;
import rh.core.persistence.model.SustituidoFupEntity;
import rh.core.persistence.model.TipoMovimientoFupEntity;

@Data
public class FullDataFUPDTO {

    private Long id;
    private Long folio;
    private String rfc;
    private String asignacionPerciboReduccionConcepto;
    private String asignacionPerciboReduccionImporte;
    private Double compensacionPartida;
    private Double compensacionTotal;
    private Double compensacionImpuesto;
    private Double compensacionTotalAPagar;
    private String compensacionDesde;
    private String compensacionHasta;
    private String observaciones;
    private LocalDate fecha;

    private String descripcionPuestoOCategoria;
    private String nuevoCentroDeTrabajo;

    private Integer status;
    private Boolean cumpleReglas;
    private Integer empleadoId;
    private Integer unidad;
    private Integer subi;
    private String cat;
    private String quincena;

    // Empleado
    private String nombre;
    private String PrimerApellido;
    private String SegundoApellido;
    private Long numeroEmpleado;
    private String region;
    private String tipoNomina;
    private String numeroSeguroSocial;
    private String centroDeTrabajo;
    private String curp;
    private String sexo;
    private Date antiguedad;
    private String nivelMaximoPreparacion;

    // Movimiento
    private List<MovimientosFupEntity> movimientosFupEntities;
    private List<TipoMovimientoFupEntity> tipoMovimientoFupEntities;

    // Datos (empleado nuevo)
    private List<SustituidoFupEntity> sustituidoFupEntities;
    private List<RecursoFupEntity> recursoFupEntities;

}

package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;


@Data
@Entity
@Table(name = "recibos_nomina")
public class RecibosNominaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "id_registro_empleado")
    private Integer idRegistroEmpleado;

    @Column(name = "id_plaza_nomina")
    private Integer idPlazaNomina;

    @Column(name = "numero_cheque")
    private Integer numeroCheque;

    @Column(name = "fecha_pago")
    private Date fechaPago;

    @Column(name = "periodo_inicial")
    private Date periodoInicial;

    @Column(name = "periodo_final")
    private Date periodoFinal;

    @Column(name = "ruta_archivo_pdf")
    private String rutaArchivoPdf;

    @Column(name = "ruta_archivo_xml")
    private String rutaArchivoXml;

    @Column(name = "fecha_creacion")
    private Date fechaCreacion;
}

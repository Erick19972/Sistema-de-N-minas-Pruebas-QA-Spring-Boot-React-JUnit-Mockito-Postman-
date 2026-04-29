package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Timestamp;

@Data
@Entity
@Table(name = "documentos_adicionales_empleado")
public class DocumentosAdicionalesEmpleadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "id_numero_empleado")
    private Integer idNumeroEmpleado;

    @Column(name = "numero_empleado")
    private String numeroEmpleado;

    @Column(name = "fecha_carga")
    private Timestamp fechaCarga;

    @Column(name = "usuario_carga_id")
    private Long usuarioCargaId;

    @Column(name = "ruta_archivo")
    private String rutaArchivo;

    @Column(name = "tipo_documento_id")
    private Integer tipoDocumentoId;

    @Column(name = "monto")
    private Double monto;

}

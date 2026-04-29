package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Date;

@Data
@Entity
@Table(name = "documentos_empleado")
public class DocumentosEmpleadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "id_registro_empleado")
    private Integer idRegistroEmpleado;

    @Column(name = "id_tramite_empleado")
    private Integer idTramiteEmpleado;

    @Column(name = "tipo_documento_id")
    private Integer tipoDocumentoId;

    @Column(name = "ruta_documento")
    private String rutaDocumento;

    @Column(name = "fecha_carga")
    private Date fechaCarga;

    @Column(name = "validado")
    private Boolean validado;

    @Column(name = "usuario_id")
    private Integer usuarioId;

    @Column(name = "fecha_validacion")
    private Date fechaValidacion;

    @Column(name = "fecha_actualizacion")
    private Date fechaActualizacion;
}

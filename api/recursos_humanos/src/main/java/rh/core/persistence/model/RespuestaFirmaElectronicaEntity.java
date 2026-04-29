package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Date;

@Data
@Entity
@Table(name = "respuesta_firma_electronica")
public class RespuestaFirmaElectronicaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "id_registro_empleado", nullable = false)
    private Integer idRegistroEmpleado;

    @Column(name = "id_tramite_empleado", nullable = false)
    private Integer idTramiteEmpleado;

    @Column(name = "tipo_documento_id", nullable = false)
    private Integer tipoDocumentoId;

    // Campos que devuelve el servicio
    @Column(name = "id_documento")
    private String idDocumento;

    @Column(name = "nombre_documento")
    private String nombreDocumento;

    @Column(name = "folio")
    private String folio;

    @Column(name = "fecha_hora_documento")
    private String fechaHoraDocumento;

    @Column(name = "cadena_original", columnDefinition = "text")
    private String cadenaOriginal;

    @Column(name = "archivo_original_id")
    private String archivoOriginalId;

    @Column(name = "archivo_firmado_id")
    private String archivoFirmadoId;

    @Column(name = "fecha_creacion")
    private Date fechaCreacion;
}

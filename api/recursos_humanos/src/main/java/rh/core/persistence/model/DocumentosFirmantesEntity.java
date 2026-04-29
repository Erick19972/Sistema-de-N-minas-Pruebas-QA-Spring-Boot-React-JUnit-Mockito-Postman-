package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;
import rh.api.sistema.configuracion.constantes.SignatureStatus;

import java.util.Date;

@Data
@Entity
@Table(name = "documentos_firmantes")
public class DocumentosFirmantesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "documento_empleado_id", nullable = false)
    private Integer documentoEmpleadoId;

    @Column(name = "firmante_id", nullable = false)
    private Integer firmanteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SignatureStatus status = SignatureStatus.PENDING;

    @Column(name = "fecha_firma")
    private Date fechaFirma;

    @Column(name="orden")
    private Integer orden;
}

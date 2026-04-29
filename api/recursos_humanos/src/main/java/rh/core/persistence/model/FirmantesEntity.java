package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "firmantes")
public class FirmantesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "usuario_id")
    private Integer usuarioId;

    @Column(name = "tipo_documento_id")
    private Integer tipoDocumentoId;

    @Column(name = "tipo_accion_id")
    private Integer tipoAccionId;

    @Column(name = "uso_firma")
    private String usoFirma;

    @Column(name = "notificar")
    private Boolean notificar;

    @Column(name="orden")
    private Integer orden;

    @Column(name = "puesto")
    private String puesto;

    @Column(name = "unidad")
    private String unidad;

    @Column(name = "habilitado")
    private Boolean habilitado;
}

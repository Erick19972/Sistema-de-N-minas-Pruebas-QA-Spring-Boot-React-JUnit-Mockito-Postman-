package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rh.api.sistema.configuracion.constantes.SignatureStatus;
import rh.core.persistence.model.DocumentosFirmantesEntity;

import java.util.List;
import java.util.Optional;

public interface DocumentosFirmantesRepository
        extends JpaRepository<DocumentosFirmantesEntity, Integer> {
    List<DocumentosFirmantesEntity> findAllByDocumentoEmpleadoId(Integer documentoId);
    Optional<DocumentosFirmantesEntity> findByDocumentoEmpleadoIdAndFirmanteId(
            Integer documentoId, Integer firmanteId);
    long countByDocumentoEmpleadoIdAndStatus(
            Integer documentoId, SignatureStatus status);

    @Query(value = """ 
           SELECT
                df.documento_empleado_id AS documentoId,
                f.id                      AS firmanteId,
                CAST(df.status AS TEXT)   AS status,
                df.fecha_firma            AS fechaFirma,
                f.usuario_id              AS usuarioId,
                f.tipo_documento_id       AS tipoDocumentoId,
                f.tipo_accion_id          AS tipoAccionId,
                ta.nombre                 AS accionNombre,
                f.uso_firma               AS usoFirma,
                f.notificar               AS notificar,
                u.rfc                     AS usuarioRfc,
                u.nombre                  AS usuarioNombre,
                f.puesto                  AS puestoName,
                f.unidad                  AS unidad,
                df.orden                  AS ordenFirma
           FROM documentos_firmantes df
           JOIN firmantes f                         ON f.id = df.firmante_id
           LEFT JOIN tipo_accion_firma_electronica ta ON ta.id = f.tipo_accion_id
           LEFT JOIN public.usuarios_registrados u   ON u.id = CAST(f.usuario_id AS bigint)
           WHERE df.documento_empleado_id IN (:docIds)
           ORDER BY df.documento_empleado_id, df.orden
    """, nativeQuery = true)
    List<FirmanteAsignadoRow> findFirmantesInfoByDocumentoIds(@Param("docIds") List<Integer> docIds);

}

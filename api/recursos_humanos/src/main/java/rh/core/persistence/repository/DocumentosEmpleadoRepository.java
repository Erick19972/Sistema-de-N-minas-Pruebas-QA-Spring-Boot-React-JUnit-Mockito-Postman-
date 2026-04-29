package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import rh.api.sistema.configuracion.documentos.DTOs.DocumentoFirmaElectronicaDTO;
import rh.core.persistence.model.DocumentosEmpleadoEntity;

import java.util.List;
import java.util.Optional;

public interface DocumentosEmpleadoRepository extends JpaRepository<DocumentosEmpleadoEntity, Integer> {

    List<DocumentosEmpleadoEntity> findAllByIdRegistroEmpleado(Integer idRegistroEmpleado);

    List<DocumentosEmpleadoEntity> findAllByIdRegistroEmpleadoAndIdTramiteEmpleado(Integer idRegistroEmpleado, Integer idTramiteEmpleado);

    List<DocumentosEmpleadoEntity> findAllByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoId(Integer idRegistroEmpleado, Integer idTramiteEmpleado, Integer tipoDocumentoId);

    @Query("""
        SELECT new rh.api.sistema.configuracion.documentos.DTOs.DocumentoFirmaElectronicaDTO(
            de.id,
            de.idRegistroEmpleado,
            de.idTramiteEmpleado,
            de.tipoDocumentoId,
            de.rutaDocumento,
            de.fechaCarga,
            de.validado,
            de.usuarioId,
            de.fechaValidacion,
            de.fechaActualizacion,
            p.rfc,
            te.tipoTramite.nombre,
            te.estatus,
            td.nombreDocumento,
            te.folio,
            CONCAT(p.nombre, ' ', p.primerApellido, ' ', COALESCE(p.segundoApellido, ''))
        )
        FROM DocumentosEmpleadoEntity de
        JOIN TramiteEmpleadoEntity te ON de.idTramiteEmpleado = te.id
        JOIN TipoDocumentoEntity td ON de.tipoDocumentoId = td.id
        JOIN EmpleadoEntity e ON de.idRegistroEmpleado = e.idNumeroEmpleado
        JOIN e.persona p
        WHERE (:folio IS NULL OR te.folio = :folio)
          AND (:tipoTramite IS NULL OR te.tipoTramite.id = :tipoTramite)
          AND (:tipoDocumentoId IS NULL OR de.tipoDocumentoId = :tipoDocumentoId)
          AND (:rfc IS NULL OR p.rfc LIKE %:rfc%)
          AND td.tipoAutorizacionId = 3
          AND te.estatus NOT IN ('EN_PROCESO','RECHAZADO')
          AND (
            (:estatusNull = true AND de.validado IS NULL) OR
            (:estatusNull = false AND de.validado = :estatus)
          )
        ORDER BY de.fechaCarga DESC
    """)
    List<DocumentoFirmaElectronicaDTO> findDetalleDocumentosFirmaElectronicaPendiente(
            @Param("folio") String folio,
            @Param("tipoTramite") Integer tipoTramite,
            @Param("tipoDocumentoId") Integer tipoDocumentoId,
            @Param("rfc") String rfc,
            @Param("estatus") Boolean estatus,
            @Param("estatusNull") boolean estatusNull
    );

    @Query("""
    SELECT new rh.api.sistema.configuracion.documentos.DTOs.DocumentoFirmaElectronicaDTO(
        de.id,
        de.idRegistroEmpleado,
        de.idTramiteEmpleado,
        de.tipoDocumentoId,
        de.rutaDocumento,
        de.fechaCarga,
        de.validado,
        de.usuarioId,
        de.fechaValidacion,
        de.fechaActualizacion,
        p.rfc,
        te.tipoTramite.nombre,
        te.estatus,
        td.nombreDocumento,
        te.folio,
        CONCAT(p.nombre, ' ', p.primerApellido, ' ', COALESCE(p.segundoApellido, ''))
    )
    FROM DocumentosEmpleadoEntity de
    JOIN TramiteEmpleadoEntity te ON de.idTramiteEmpleado = te.id
    JOIN TipoDocumentoEntity td ON de.tipoDocumentoId = td.id
    JOIN EmpleadoEntity e ON de.idRegistroEmpleado = e.idNumeroEmpleado
    JOIN e.persona p
    WHERE (:folio IS NULL OR te.folio = :folio)
      AND (:tipoTramite IS NULL OR te.tipoTramite.id = :tipoTramite)
      AND (:tipoDocumentoId IS NULL OR de.tipoDocumentoId = :tipoDocumentoId)
      AND (:rfc IS NULL OR p.rfc LIKE %:rfc%)
      AND td.tipoAutorizacionId = 3
      AND te.estatus NOT IN ('EN_PROCESO','RECHAZADO')
    ORDER BY de.fechaCarga DESC
""")
    List<DocumentoFirmaElectronicaDTO> findDetalleDocumentosFirmaElectronicaPendienteSinEstatus(
            @Param("folio") String folio,
            @Param("tipoTramite") Integer tipoTramite,
            @Param("tipoDocumentoId") Integer tipoDocumentoId,
            @Param("rfc") String rfc
    );

    Optional<DocumentosEmpleadoEntity>
    findFirstByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoId(
            Integer idRegistroEmpleado,
            Integer idTramiteEmpleado,
            Integer tipoDocumentoId
    );

    Optional<DocumentosEmpleadoEntity>
    findByIdTramiteEmpleadoAndTipoDocumentoId(Integer idTramiteEmpleado, Integer tipoDocumentoId);


    // Obtener el último (por id desc)
    Optional<DocumentosEmpleadoEntity>
    findTopByIdRegistroEmpleadoAndIdTramiteEmpleadoAndTipoDocumentoIdOrderByIdDesc(
            Integer idRegistroEmpleado,
            Integer idTramiteEmpleado,
            Integer tipoDocumentoId
    );

    // Borrar duplicados dejando uno (usa nombres EXACTOS de la entidad)
    @Transactional
    @Modifying
    @Query("DELETE FROM DocumentosEmpleadoEntity d " +
            "WHERE d.idRegistroEmpleado = :empId " +
            "AND d.idTramiteEmpleado = :tramId " +
            "AND d.tipoDocumentoId = :tipoDoc " +
            "AND d.id <> :keepId")
    void deleteDuplicatesKeepingOne(@Param("empId") Integer empId,
                                    @Param("tramId") Integer tramId,
                                    @Param("tipoDoc") Integer tipoDoc,
                                    @Param("keepId") Integer keepId);

}

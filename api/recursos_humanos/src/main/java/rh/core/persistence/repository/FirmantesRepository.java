package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rh.api.sistema.configuracion.documentos.DTOs.FirmanteInfoDto;
import rh.core.persistence.model.FirmantesEntity;

import java.util.List;
import java.util.Optional;

public interface FirmantesRepository extends JpaRepository<FirmantesEntity, Integer> {

    @Query("""
    SELECT f.id, f.usuarioId, f.tipoDocumentoId, f.tipoAccionId, ta.nombre,
           f.usoFirma, f.notificar, u.rfc, u.nombre,
           f.puesto, f.unidad, f.orden
    FROM FirmantesEntity f
    JOIN UsuarioRegistrado u ON f.usuarioId = u.id
    JOIN TipoAccionFirmaElectronicaEntity ta ON f.tipoAccionId = ta.id
    WHERE (:tipoDocumentoId IS NULL OR f.tipoDocumentoId = :tipoDocumentoId) and ( :habilitado IS NULL or f.habilitado = :habilitado )""")
    List<Object[]> findAllWithPuestoUnidadAndUser(@Param("tipoDocumentoId") Integer tipoDocumentoId, @Param("habilitado") Boolean habilitado);

    @Query(value = """
    SELECT 
      f.id,
      f.usuario_id,
      f.tipo_documento_id,
      f.tipo_accion_id,
      ta.nombre AS accionNombre,
      f.uso_firma,
      f.notificar,
      ur.rfc AS usuarioRfc,
      ur.nombre AS usuarioNombre,
      f.puesto AS puesto,
      f.unidad AS unidad
    FROM firmantes f
    JOIN tipo_accion_firma_electronica ta ON ta.id = f.tipo_accion_id
    JOIN usuarios_registrados ur ON ur.id = f.usuario_id
    WHERE f.id = :idFirmante
""", nativeQuery = true)
    List<Object[]> findOneWithPuestoUnidadAndUser(@Param("idFirmante") Integer idFirmante);

    List<FirmantesEntity> findAllByTipoDocumentoIdAndHabilitado(Integer tipoDocumentoId, Boolean habilitado);
}


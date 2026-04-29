package rh.core.persistence.repository;

import java.sql.Timestamp;

/**
 * Proyección para traer, en un solo query, todos los firmantes de muchos documentos.
 */
public interface FirmanteAsignadoRow {
    Integer getDocumentoId();
    Integer getFirmanteId();
    String  getStatus();       // status de DocumentosFirmantes (enum a texto)
    Timestamp getFechaFirma();

    Integer getUsuarioId();
    Integer getTipoDocumentoId();
    Integer getTipoAccionId();
    String  getAccionNombre();
    String  getUsoFirma();
    Boolean getNotificar();
    String  getUsuarioRfc();
    String  getUsuarioNombre();
    String  getPuestoName();
    String  getUnidad();
    Integer getOrdenFirma();
}

package rh.api.sistema.configuracion.constantes;

import java.util.HashMap;
import java.util.Map;

public enum TipoDocumento {
    ACTA(1, "Acta de Nacimiento"),
    CURP(2, "CURP"),
    INE(3, "Credencial de Elector"),
    CONSTANCIA(4, "Constancia de Situación Fiscal"),
    NDDP(5, "Notificacion de Declaración Patrimonial"),
    MILITAR(6, "Cartilla Militar"),
    IMSSIMPRESIONMAGNETICA(7, "IMSS Impresión Magnética"),
    FORMATODEALTAIMSS(8, "Formato de Alta para el IMSS"),
    CARTADENOINHABILITACION(9, "Carta de No Inhabilitación"),
    SOLICITUDTRABAJO(10, "Solicitud de Trabajo"),
    CARTADEATECEDENTES(11, "Carta de Antecedentes no Penales"),
    CM(12, "Certificado Médico"),
    CD(13, "Comprobante de domicilio"),
    ECB(14, "Estado de Cuenta Bancario"),
    CADP(15, "Copia del Acuse de Declaracion Patrimonial"),
    FILIACION(16, "Documento de filiacion"),
    ORDENPRESENTACIONCN(17, "Orden de presentacion con nombramiento"),
    ORDEBPRESENTACIONSN(18, "Orden de presentacion sin nombramiento"),
    INICIOLABORES(19, "Inicio de labores"),
    HORARIOLABORES(20, "Horario de labores"),
    FUP(21, "FUP"),
    CV(22, "CV"),
    ESTUDIOS(24, "Comprobante de estudios ");


    private final int id;
    private final String nombre_documento;

    TipoDocumento(int id, String nombre_documento) {
        this.id = id;
        this.nombre_documento = nombre_documento;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre_documento;
    }

    private static final Map<Integer, TipoDocumento> mapPorId = new HashMap<>();

    static {
        for (TipoDocumento tipo : TipoDocumento.values()) {
            mapPorId.put(tipo.id, tipo);
        }
    }

    public static String obtenerNombrePorId(int id) {
        TipoDocumento tipo = mapPorId.get(id);
        return tipo != null ? tipo.getNombre() : "DOCUMENTO";
    }
}

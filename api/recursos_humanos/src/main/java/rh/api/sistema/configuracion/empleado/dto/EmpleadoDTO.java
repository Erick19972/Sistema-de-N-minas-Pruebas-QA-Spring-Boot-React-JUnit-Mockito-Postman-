package rh.api.sistema.configuracion.empleado.dto;

import java.io.Serializable;

import lombok.Data;
import rh.api.sistema.configuracion.personas.PersonaDTO;
/**
 * Objeto de transferencia de datos (DTO) que representa la información de un
 * empleado. Implementa {@link Serializable} para permitir su uso en operaciones
 * de IO y transporte a través de redes o frameworks que requieran serialización.
 */
@Data
public class EmpleadoDTO implements Serializable{


    private static final long serialVersionUID = 1L;

    /**
     * Identificador numérico único del empleado.
     */
    private Integer idNumeroEmpleado;

    /**
     * Cédula profesional o número de identificación académica del empleado.
     */
    private String cedula;

    /**
     * Año en que el empleado egresó de su institución educativa.
     */
    private Integer anioEgreso;

    /**
     * Identificador del nivel máximo de estudios alcanzado por el empleado.
     * Suele corresponder a un catálogo o lista de niveles académicos.
     */
    private String nivelMaximoDeEstudiosId;

    /**
     * Nombre de la institución educativa de la que el empleado egresó.
     */
    private String escuelaEgreso;

    /**
     * Código o identificador del área o departamento al que pertenece el empleado.
     */
    private Integer area;

    /**
     * Indicador de activo/inactivo para el empleado. Puede tomar valores como
     * "A" para activo o "I" para inactivo, según el convenio de la aplicación.
     */
    private String actInact;

    /**
     * Dirección de correo electrónico del empleado.
     */
    private String email;

    /**
     * Número telefónico de contacto del empleado.
     */
    private String telefono;

    /**
     * Número de Seguro Social (NSS) del empleado.
     */
    private String nss;

    /**
     * Clave Única de Registro de Población (CURP) del empleado.
     */
    private String curp;

    /**
     * Identificador del género del empleado. Puede corresponder a un catálogo
     * de géneros (por ejemplo, 1 = Masculino, 2 = Femenino, etc.).
     */
    private Integer generoId;

    /**
     * Identificador del estado civil del empleado. Corresponde a un catálogo
     * de estados civiles (por ejemplo, "SOLTERO", "CASADO", etc.).
     */
    private String estadoCivilId;

    /**
     * Identificador de filiación, que puede corresponder a la relación
     * familiar o vínculo del empleado, en caso de aplicarse.
     */
    private Integer filiacionId;

    /**
     * Información personal del empleado. Representada por un objeto
     * {@link PersonaDTO} que contiene datos como nombre, fecha de nacimiento, etc.
     */
    private PersonaDTO persona;

    /**
     * Folio de la credencial del empleado, que puede utilizarse para
     * identificarlo dentro del sistema de acceso o validaciones internas.
     */
    private String folioCredencial;

}

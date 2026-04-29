package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "tipo_folio")
public class TipoFolioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id; // Id tipo trámite

    @Column(name = "descripcion")
    private String descripcion; // Ej: "Filiación", "Formato Único Personal"

    @Column(name = "prefijo")
    private String prefijo; // Ej: "FI" para Filiación, para FUP no lleva nada, y para trámite TR

    // ==== NUEVOS CAMPOS ====

    @Column(name = "folio_inicial")
    private Integer folioInicial; // Valor inicial del consecutivo (ej. 1)

    @Column(name = "longitud")
    private Integer longitud; // Cantidad de dígitos del bloque numérico (padding)

    @Column(name = "numerica")
    private Boolean numerica; // true = folio sólo numérico (sin prefijo/sufijo), false = compuesto

    @Column(name = "sufijo")
    private String sufijo; // Texto al final del folio (opcional)

    @Column(name = "separador", length = 1)
    private String separador; // Separador entre partes (ej. "-", "/", o null/"")

    @Column(name = "incremental")
    private Integer incremental; // Paso de incremento del consecutivo (normalmente 1)

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_reinicio")
    private Date fechaReinicio; // Fecha para reiniciar consecutivo (si aplica)
}
